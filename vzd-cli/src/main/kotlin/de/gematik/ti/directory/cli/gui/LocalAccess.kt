/*
 * Copyright (Change Date see Readme), gematik GmbH
 *
 * Licensed under the EUPL, Version 1.2 or - as soon they will be approved by the
 * European Commission – subsequent versions of the EUPL (the "Licence").
 * You may not use this work except in compliance with the Licence.
 *
 * You find a copy of the Licence in the "Licence" file or at
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 *
 * Unless required by applicable law or agreed to in writing,
 * software distributed under the Licence is distributed on an "AS IS" basis,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either expressed or implied.
 * In case of changes by gematik find details in the "Readme" file.
 *
 * See the Licence for the specific language governing permissions and limitations under the Licence.
 *
 * *******
 *
 * For additional notes and disclaimer from gematik and in case of changes by gematik,
 * find details in the "Readme" file.
 */

package de.gematik.ti.directory.cli.gui

import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import java.util.concurrent.atomic.AtomicBoolean

const val SESSION_COOKIE = "vzd-session"
const val SESSION_PATH = "/_session"

private const val CONTENT_SECURITY_POLICY =
    "default-src 'self'; script-src 'self' 'unsafe-inline'; style-src 'self' 'unsafe-inline'; " +
        "img-src 'self' data:; font-src 'self' data:; connect-src 'self'; object-src 'none'; " +
        "base-uri 'self'; form-action 'self'; frame-ancestors 'none'"

/**
 * Protects the local GUI server against other local users and against web pages
 * in the user's browser (DNS rebinding, CSRF). Loopback binding alone does not.
 */
class LocalAccess(
    val port: Int,
    private val loginToken: String = randomToken(),
    val sessionToken: String = randomToken(),
) {
    private val loginTokenUsed = AtomicBoolean(false)

    private val allowedHosts = setOf("127.0.0.1:$port", "localhost:$port")
    private val allowedOrigins = allowedHosts.map { "http://$it" }.toSet()

    val loginUrl: String get() = "http://127.0.0.1:$port$SESSION_PATH?token=$loginToken"

    fun isHostAllowed(host: String?) = host != null && host.lowercase() in allowedHosts

    fun isOriginAllowed(origin: String?) = origin == null || origin in allowedOrigins

    fun isSessionValid(cookie: String?) = cookie != null && constantTimeEquals(cookie, sessionToken)

    /** The login token is single use: it ends up in the browser history. */
    fun consumeLoginToken(candidate: String?): Boolean =
        candidate != null && constantTimeEquals(candidate, loginToken) && loginTokenUsed.compareAndSet(false, true)

    companion object {
        private val random = SecureRandom()

        fun randomToken(): String {
            val bytes = ByteArray(32)
            random.nextBytes(bytes)
            return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes)
        }

        private fun constantTimeEquals(
            a: String,
            b: String,
        ) = MessageDigest.isEqual(a.toByteArray(), b.toByteArray())
    }
}

fun Application.installLocalAccess(access: LocalAccess) {
    intercept(ApplicationCallPipeline.Plugins) {
        val headers = call.response.headers
        headers.append("Content-Security-Policy", CONTENT_SECURITY_POLICY)
        headers.append("X-Content-Type-Options", "nosniff")
        headers.append("X-Frame-Options", "DENY")
        headers.append("Referrer-Policy", "no-referrer")
        headers.append("Cache-Control", "no-store")

        if (!access.isHostAllowed(call.request.headers[HttpHeaders.Host])) {
            call.respond(HttpStatusCode.Forbidden)
            finish()
            return@intercept
        }

        val path = call.request.path()

        if (path == SESSION_PATH && call.request.httpMethod == HttpMethod.Get) {
            if (access.consumeLoginToken(call.request.queryParameters["token"])) {
                call.response.cookies.append(
                    name = SESSION_COOKIE,
                    value = access.sessionToken,
                    path = "/",
                    httpOnly = true,
                    extensions = mapOf("SameSite" to "Strict"),
                )
                call.respondRedirect("/", permanent = false)
            } else {
                call.respond(HttpStatusCode.Unauthorized)
            }
            finish()
            return@intercept
        }

        if (path == "/api" || path.startsWith("/api/")) {
            if (!access.isOriginAllowed(call.request.headers[HttpHeaders.Origin])) {
                call.respond(HttpStatusCode.Forbidden)
                finish()
            } else if (!access.isSessionValid(call.request.cookies[SESSION_COOKIE])) {
                call.respond(HttpStatusCode.Unauthorized)
                finish()
            }
        }
    }
}
