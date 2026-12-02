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

import controllers.GetCountry
import controllers.actions.*
import formats.Format.dateFormatter
import logging.Logging
import models.{ActiveTraderResult, Country}
import pages.Waypoints
import play.api.i18n.{I18nSupport, MessagesApi}
import play.api.mvc.{Action, AnyContent, MessagesControllerComponents}
import queries.ActiveTraderResultQuery
import uk.gov.hmrc.play.bootstrap.frontend.controller.FrontendBaseController
import utils.AmendWaypoints.AmendWaypointsOps
import views.html.euDetails.FixedEstablishmentVRNAlreadyRegisteredView

import java.time.LocalDate
import javax.inject.Inject

class FixedEstablishmentVRNAlreadyRegisteredController @Inject()(
                                                                  override val messagesApi: MessagesApi,
                                                                  cc: AuthenticatedControllerComponents,
                                                                  view: FixedEstablishmentVRNAlreadyRegisteredView
                                                                ) extends FrontendBaseController with I18nSupport with GetCountry with Logging {

  protected val controllerComponents: MessagesControllerComponents = cc

  def onPageLoad(waypoints: Waypoints, countryCode: String): Action[AnyContent] = {
    cc.authAndGetData(waypoints.registrationModificationMode) {
      implicit request =>

        val activeTrader: ActiveTraderResult = request.userAnswers.get(ActiveTraderResultQuery) match {
          case Some(answers) => answers
          case _ =>
            val message: String = "No active trader result retrieved"
            val exception: Exception = new Exception(message)
            logger.error(message)
            throw exception
        }

        val formattedExclusionEffectiveDate: Option[String] = activeTrader.exclusionEffectiveDate.map(LocalDate.parse(_).format(dateFormatter))
        
        Country.fromCountryCode(countryCode).map { country =>
          Ok(view(country.name, formattedExclusionEffectiveDate, activeTrader.isReversal))
        }.getOrElse(throw new RuntimeException(s"countryCode $countryCode not found"))
    }
  }
}
