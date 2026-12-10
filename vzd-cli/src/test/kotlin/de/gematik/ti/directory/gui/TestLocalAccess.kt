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

package de.gematik.ti.directory.gui

import de.gematik.ti.directory.cli.gui.LocalAccess
import io.kotest.core.spec.style.FeatureSpec
import io.kotest.matchers.shouldBe

class TestLocalAccess :
    FeatureSpec({

        feature("LocalAccess") {
            val access = LocalAccess(port = 57036, loginToken = "login", sessionToken = "session")

            scenario("accepts only loopback hosts with the served port") {
                access.isHostAllowed("127.0.0.1:57036") shouldBe true
                access.isHostAllowed("LOCALHOST:57036") shouldBe true
                access.isHostAllowed("evil.example:57036") shouldBe false
                access.isHostAllowed("127.0.0.1:1234") shouldBe false
                access.isHostAllowed(null) shouldBe false
            }

            scenario("rejects foreign origins") {
                access.isOriginAllowed(null) shouldBe true
                access.isOriginAllowed("http://127.0.0.1:57036") shouldBe true
                access.isOriginAllowed("http://evil.example") shouldBe false
            }

            scenario("login token is single use") {
                access.consumeLoginToken("wrong") shouldBe false
                access.consumeLoginToken("login") shouldBe true
                access.consumeLoginToken("login") shouldBe false
            }

            scenario("validates the session cookie") {
                access.isSessionValid("session") shouldBe true
                access.isSessionValid("other") shouldBe false
                access.isSessionValid(null) shouldBe false
            }
        }
    })
