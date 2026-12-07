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

package controllers.actions

import controllers.SetActiveTraderResult
import logging.Logging
import models.core.Match
import models.requests.AuthenticatedDataRequest
import play.api.mvc.Results.Redirect
import play.api.mvc.{ActionFilter, Result}
import repositories.AuthenticatedUserAnswersRepository
import services.core.CoreRegistrationValidationService
import uk.gov.hmrc.http.HeaderCarrier
import uk.gov.hmrc.play.http.HeaderCarrierConverter

import java.time.Clock
import javax.inject.Inject
import scala.concurrent.{ExecutionContext, Future}

class CheckOtherCountryRegistrationFilterImpl @Inject()(
                                                         registrationModificationMode: RegistrationModificationMode,
                                                         service: CoreRegistrationValidationService,
                                                         clock: Clock,
                                                         sessionRepository: AuthenticatedUserAnswersRepository
                                                       )(implicit val executionContext: ExecutionContext)
  extends ActionFilter[AuthenticatedDataRequest] with Logging with SetActiveTraderResult {

  override protected def filter[A](request: AuthenticatedDataRequest[A]): Future[Option[Result]] = {

    implicit val hc: HeaderCarrier = HeaderCarrierConverter.fromRequestAndSession(request, request.session)

    service.searchUkVrn(request.vrn)(hc, request).flatMap {
      case _ if registrationModificationMode == AmendingActiveRegistration =>
        Future.successful(None)
        
      case Some(activeMatch) if activeMatch.isActiveTrader(clock) =>
        setActiveTraderResultAndRedirect(
          activeMatch = activeMatch,
          sessionRepository = sessionRepository,
          redirect = controllers.filters.routes.AlreadyRegisteredOtherCountryController.onPageLoad(activeMatch.memberState)
        )(request, executionContext).map(Some(_))

      case Some(activeMatch) if activeMatch.isQuarantinedTrader(clock) =>
        Future.successful(Some(Redirect(
          controllers.filters.routes.OtherCountryExcludedAndQuarantinedController.onPageLoad(
            activeMatch.memberState,
            activeMatch.getEffectiveDate)
        )))

      case _ =>
        Future.successful(None)
    }
  }
}

class CheckOtherCountryRegistrationFilter @Inject()(
                                                     service: CoreRegistrationValidationService,
                                                     clock: Clock,
                                                     sessionRepository: AuthenticatedUserAnswersRepository
                                                   )(implicit val executionContext: ExecutionContext) {
  def apply(registrationModificationMode: RegistrationModificationMode): CheckOtherCountryRegistrationFilterImpl = {
    new CheckOtherCountryRegistrationFilterImpl(registrationModificationMode, service, clock, sessionRepository)
  }
}