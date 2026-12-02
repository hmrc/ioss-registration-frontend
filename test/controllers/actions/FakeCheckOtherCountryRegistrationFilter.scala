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

import models.requests.AuthenticatedDataRequest
import org.scalatestplus.mockito.MockitoSugar.mock
import play.api.mvc.Result
import repositories.AuthenticatedUserAnswersRepository
import services.core.CoreRegistrationValidationService

import java.time.Clock
import scala.concurrent.{ExecutionContext, Future}

class FakeCheckOtherCountryRegistrationFilterImpl() extends CheckOtherCountryRegistrationFilterImpl(
  registrationModificationMode = NotModifyingExistingRegistration,
  mock[CoreRegistrationValidationService],
  mock[Clock],
  mock[AuthenticatedUserAnswersRepository]
)(ExecutionContext.Implicits.global) {

  override protected def filter[A](request: AuthenticatedDataRequest[A]): Future[Option[Result]] = {
    Future.successful(None)
  }

}

class FakeCheckOtherCountryRegistrationFilter() extends CheckOtherCountryRegistrationFilter(
  mock[CoreRegistrationValidationService],
  mock[Clock],
  mock[AuthenticatedUserAnswersRepository]
)(ExecutionContext.Implicits.global) {
  override def apply(registrationModificationMode: RegistrationModificationMode): CheckOtherCountryRegistrationFilterImpl =
    new FakeCheckOtherCountryRegistrationFilterImpl
}
