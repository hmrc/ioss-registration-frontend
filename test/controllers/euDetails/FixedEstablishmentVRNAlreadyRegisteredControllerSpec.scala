/*
 * Copyright 2026 HM Revenue & Customs
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package controllers.euDetails

import base.SpecBase
import formats.Format.dateFormatter
import models.{ActiveTraderResult, Country, Index}
import pages.EmptyWaypoints
import pages.euDetails.EuCountryPage
import play.api.test.FakeRequest
import play.api.test.Helpers.*
import queries.ActiveTraderResultQuery
import views.html.euDetails.FixedEstablishmentVRNAlreadyRegisteredView

import java.time.{Clock, Instant, LocalDate, ZoneId}

class FixedEstablishmentVRNAlreadyRegisteredControllerSpec extends SpecBase {

  private val countryIndex: Index = Index(0)

  "FixedEstablishmentVRNAlreadyRegistered Controller" - {

    ".onPageLoad" - {

      "must return OK and the correct view for a GET" in {

        val activeTraderResult = ActiveTraderResult(
          isReversal = false,
          exclusionEffectiveDate = None
        )

        val country: Country = arbitraryCountry.arbitrary.sample.value

        val userAnswers = basicUserAnswersWithVatInfo
          .set(EuCountryPage(countryIndex), country).success.value
          .set(ActiveTraderResultQuery, activeTraderResult).success.value

        val application = applicationBuilder(userAnswers = Some(userAnswers)).build()

        running(application) {
          val request = FakeRequest(GET, routes.FixedEstablishmentVRNAlreadyRegisteredController.onPageLoad(EmptyWaypoints, country.code).url)

          val result = route(application, request).value

          val view = application.injector.instanceOf[FixedEstablishmentVRNAlreadyRegisteredView]

          status(result) mustEqual OK
          contentAsString(result) mustEqual view(country.name, None, isReversal = false)(request, messages(application)).toString
        }
      }

      "must return OK and the correct view for a GET when exclusion effective date exists" in {

        val exclusionEffectiveDate: Option[String] = Some(LocalDate.now(stubClockAtArbitraryDate).minusDays(1).toString)

        val activeTraderResult = ActiveTraderResult(
          isReversal = false,
          exclusionEffectiveDate = exclusionEffectiveDate
        )

        val formattedExclusionEffectiveDate: Option[String] = exclusionEffectiveDate.map(LocalDate.parse(_).format(dateFormatter))

        val country: Country = arbitraryCountry.arbitrary.sample.value

        val userAnswers = basicUserAnswersWithVatInfo
          .set(EuCountryPage(countryIndex), country).success.value
          .set(ActiveTraderResultQuery, activeTraderResult).success.value

        val application = applicationBuilder(userAnswers = Some(userAnswers)).build()

        running(application) {
          val request = FakeRequest(GET, routes.FixedEstablishmentVRNAlreadyRegisteredController.onPageLoad(EmptyWaypoints, country.code).url)

          val result = route(application, request).value

          val view = application.injector.instanceOf[FixedEstablishmentVRNAlreadyRegisteredView]

          status(result) mustEqual OK
          contentAsString(result) mustEqual view(country.name, formattedExclusionEffectiveDate, isReversal = false)(request, messages(application)).toString
        }
      }
    }

  }
}
