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

package controllers.filters

import controllers.actions.*
import formats.Format.dateFormatter
import models.{ActiveTraderResult, Country}
import play.api.Logging
import play.api.i18n.{I18nSupport, MessagesApi}
import play.api.mvc.{Action, AnyContent, MessagesControllerComponents}
import queries.ActiveTraderResultQuery
import uk.gov.hmrc.play.bootstrap.frontend.controller.FrontendBaseController
import views.html.filters.AlreadyRegisteredOtherCountryView

import java.time.LocalDate
import javax.inject.Inject

class AlreadyRegisteredOtherCountryController @Inject()(
                                                         override val messagesApi: MessagesApi,
                                                         cc: AuthenticatedControllerComponents,
                                                         view: AlreadyRegisteredOtherCountryView
                                                       ) extends FrontendBaseController with I18nSupport with Logging {

  protected val controllerComponents: MessagesControllerComponents = cc

  def onPageLoad(countryCode: String): Action[AnyContent] = cc.authAndGetOptionalData() {
    implicit request =>

      val activeTrader: Option[ActiveTraderResult] = request.userAnswers.flatMap(_.get(ActiveTraderResultQuery))

      val formattedExclusionEffectiveDate: Option[String] = activeTrader.flatMap(_.exclusionEffectiveDate).map(LocalDate.parse(_).format(dateFormatter))
      
      val isReversal: Boolean = activeTrader.exists(_.isReversal)

      Ok(view(Country.getCountryName(countryCode), formattedExclusionEffectiveDate, isReversal))
  }
}
