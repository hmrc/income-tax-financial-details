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

package utils

import models.financialDetails.hip.*

import java.time.LocalDate


case class AChargesResponse(model: ChargesHipResponse =
                            ChargesHipResponse(
                              taxpayerDetails = TaxpayerDetailsHip("NINO", "BB123456A", "ITSA"),
                              balanceDetails = BalanceDetailsHip(0.0, None, 0.0, None, 0.0, None, 0.0, None, None, None, None),
                              codingDetails = Nil, documentDetails = Nil, financialDetails = Nil
                            )) {

  def withAvailableCredit(availableCredit: BigDecimal): AChargesResponse = {
    val balanceDetails = model.balanceDetails
      .copy(totalCreditAvailableForRepayment = Some(availableCredit))
    AChargesResponse(model.copy(balanceDetails = balanceDetails))
  }

  def withAllocatedFutureCredit(allocatedCredit: BigDecimal): AChargesResponse = {
    val balanceDetails = model.balanceDetails
      .copy(allocatedCreditForFutureCharges = Some(allocatedCredit))
    AChargesResponse(model.copy(balanceDetails = balanceDetails))
  }

  def withTotalCredit(totalCredit: BigDecimal): AChargesResponse = {
    val balanceDetails = model.balanceDetails
      .copy(totalCredit = Some(totalCredit))
    AChargesResponse(model.copy(balanceDetails = balanceDetails))
  }

  def withUnallocatedCredit(unallocatedCredit: BigDecimal): AChargesResponse = {
    val balanceDetails = model.balanceDetails
      .copy(unallocatedCredit = Some(unallocatedCredit))
    AChargesResponse(model.copy(balanceDetails = balanceDetails))
  }

  def withFirstRefundRequest(amount: BigDecimal): AChargesResponse = {
    val balanceDetails = model.balanceDetails
      .copy(firstPendingAmountRequested = Some(amount))
    AChargesResponse(model.copy(balanceDetails = balanceDetails))
  }

  def withSecondRefundRequest(amount: BigDecimal): AChargesResponse = {
    val balanceDetails = model.balanceDetails
      .copy(secondPendingAmountRequested = Some(amount))
    AChargesResponse(model.copy(balanceDetails = balanceDetails))
  }

  private def addToModel(documentAndFinancialDetails: (DocumentDetailHip, FinancialDetailHip)): AChargesResponse = {
    AChargesResponse(model.copy(
      documentDetails = model.documentDetails :+ documentAndFinancialDetails._1,
      financialDetails = model.financialDetails :+ documentAndFinancialDetails._2))
  }

  def withCutoverCredit(transactionId: String, dueDate: LocalDate, outstandingAmount: BigDecimal) = {
    withCustomMainTransaction(transactionId, dueDate, outstandingAmount, Some("ITSA Cutover Credits"), Some("6110"))
  }

  def withBalancingChargeCredit(transactionId: String, dueDate: LocalDate, outstandingAmount: BigDecimal) = {
    withCustomMainTransaction(transactionId, dueDate, outstandingAmount, Some("SA Balancing Charge Credit"), Some("4905"))
  }

  def withRepaymentInterest(transactionId: String, dueDate: LocalDate, outstandingAmount: BigDecimal) = {
    withCustomMainTransaction(transactionId, dueDate, outstandingAmount, Some("SA Repayment Supplement Credit"), Some("6020"))
  }

  def withMfaCredit(transactionId: String, dueDate: LocalDate, outstandingAmount: BigDecimal) = {
    withCustomMainTransaction(transactionId, dueDate, outstandingAmount, Some("ITSA Overpayment Relief"), Some("4004"))
  }

  def withPayment(transactionId: String, dueDate: LocalDate, effectiveDateOfPayment: LocalDate, outstandingAmount: BigDecimal) = {
    withCustomMainTransaction(transactionId, dueDate, outstandingAmount, Some("Payment"), Some("0060"), Some(effectiveDateOfPayment))
  }

  def withCustomMainTransaction(transactionId: String, dueDate: LocalDate, outstandingAmount: BigDecimal, mainType: Option[String], mainTransaction: Option[String], effectiveDateOfPayment: Option[LocalDate] = None, dunningLock: Option[String] = None) = {
    val documentAndFinancialDetails = details(
      transactionId = transactionId,
      taxYear = dueDate.getYear,
      mainType = mainType,
      mainTransaction = mainTransaction,
      originalAmount = -1000.0,
      outstandingAmount = outstandingAmount,
      dueDate = dueDate,
      effectiveDateOfPayment = effectiveDateOfPayment,
      dunningLock = dunningLock)
    addToModel(documentAndFinancialDetails)
  }

  def withDunningLockedCharge(transactionId: String, dueDate: LocalDate, outstandingAmount: BigDecimal, dunningLock: String = "Stand over order") = {
    withCustomMainTransaction(transactionId, dueDate, outstandingAmount, mainType = None, mainTransaction = None, dunningLock = Some(dunningLock))
  }

  def get(): ChargesHipResponse = model

  private def details(transactionId: String,
                      taxYear: Int,
                      mainType: Option[String],
                      mainTransaction: Option[String],
                      originalAmount: BigDecimal,
                      outstandingAmount: BigDecimal,
                      dueDate: LocalDate,
                      effectiveDateOfPayment: Option[LocalDate],
                      dunningLock: Option[String] = None
                     ): (DocumentDetailHip, FinancialDetailHip) = {

    val dd = DocumentDetailHip(
      taxYear = taxYear,
      transactionId = transactionId,
      formBundleNumber = None,
      creditReason = None,
      documentDate = dueDate,
      documentText = None,
      documentDueDate = Some(dueDate),
      documentDescription = None,
      originalAmount = originalAmount,
      outstandingAmount = outstandingAmount,
      poaRelevantAmount = None,
      statisticalFlag = "",
      informationCode = None,
      paymentLot = None,
      paymentLotItem = None,
      effectiveDateOfPayment = effectiveDateOfPayment,
      accruingInterestAmount = None,
      interestRate = None,
      interestFromDate = None,
      interestEndDate = None,
      latePaymentInterestId = None,
      lpiWithDunningLock = None,
      interestOutstandingAmount = None,
      amountCodedOut = None
    )

    val fd = FinancialDetailHip(
      taxYear = s"$taxYear",
      transactionId = transactionId,
      chargeReference = None,
      originalAmount = Some(originalAmount),
      outstandingAmount = Some(outstandingAmount),
      clearedAmount = None,
      chargeType = None,
      mainType = mainType,
      mainTransaction = mainTransaction,
      accruedInterest = None,
      items = dunningLock.map(lock => Seq(SubItemHip.empty.copy(dunningLock = Some(lock))))
    )

    (dd, fd)
  }
}
