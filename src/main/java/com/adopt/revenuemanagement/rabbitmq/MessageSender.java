//package com.adopt.revenuemanagement.rabbitmq;
//
//import com.adopt.revenuemanagement.core.dto.invoice.UpdateInvoiceNumberMessage;
//import com.adopt.revenuemanagement.core.service.prepaid.PrepaidInvoiceCharges;
//import com.adopt.revenuemanagement.core.service.prepaid.UpdateCprMessage;
//import com.adopt.revenuemanagement.rabbitmq.messages.*;
//import com.adopt.revenuemanagement.rabbitmq.messages.DataSharedMessages.CustomerPackageRelMessage;
//import com.adopt.revenuemanagement.rabbitmq.messages.DataSharedMessages.OrganizationInvoiceRejectMesssage;
//import com.adopt.revenuemanagement.rabbitmq.messages.DataSharedMessages.PartnerAmountMessage;
//import com.adopt.revenuemanagement.rabbitmq.messages.DataSharedMessages.ProductManagreementMessage.CreditDebitDocMessage;
//import com.adopt.revenuemanagement.rabbitmq.messages.DataSharedMessages.ProductManagreementMessage.CreditDocIdsMessages;
//import com.adopt.revenuemanagement.rabbitmq.messages.DataSharedMessages.ProductManagreementMessage.ListOfCreditDocForBatch;
//import com.adopt.revenuemanagement.rabbitmq.messages.DataSharedMessages.UpdateCustplanMappingMessage;
//import org.apache.commons.logging.Log;
//import org.apache.commons.logging.LogFactory;
//import org.springframework.amqp.rabbit.core.RabbitTemplate;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Component;
//
//@Component
//public class MessageSender
//{
//	private static Log log = LogFactory.getLog(MessageSender.class);
//
//	@Autowired
//	private RabbitTemplate rabbitTemplate;
//
//	public String send(	CustomMessage message, String queueName)
//	{
//		rabbitTemplate.convertAndSend(RabbitMqConstants.ADOPT_EXCHANGE, queueName, message);
//		log.info("Send msg  "+ message);
//		return "Message Published";
//	}
//
//	public String send(PrepaidInvoiceCharges message, String queueName)
//	{
//		rabbitTemplate.convertAndSend(RabbitMqConstants.ADOPT_EXCHANGE, queueName, message);
//		//log.info("Send msg  "+ message);
//		return "Message Published";
//	}
//	public String send(CustomerPackageRelMessage message, String queueName) {
//		rabbitTemplate.convertAndSend(RabbitMqConstants.ADOPT_EXCHANGE, queueName, message);
//		log.info("Send msg  " + message);
//		return "Message Published";
//	}
//
//	public String send(CreditDocMessageList message, String queueName) {
//		rabbitTemplate.convertAndSend(RabbitMqConstants.ADOPT_EXCHANGE, queueName, message);
//		log.info("Send msg  " + message);
//		return "Message Published";
//	}
//	public String send(VoidInvoiceMessage message, String queueName) {
//		rabbitTemplate.convertAndSend(RabbitMqConstants.ADOPT_EXCHANGE, queueName, message);
//		log.info("Send msg  " + message);
//		return "Message Published";
//	}
//
//	public String send(PartnerAmountMessage message, String queueName) {
//		rabbitTemplate.convertAndSend(RabbitMqConstants.ADOPT_EXCHANGE, queueName, message);
//		log.info("Send msg  " + message);
//		return "Message Published";
//	}
//
//	public String send(OrganizationInvoiceRejectMesssage message, String queueName) {
//		rabbitTemplate.convertAndSend(RabbitMqConstants.ADOPT_EXCHANGE, queueName, message);
//		log.info("Send msg  " + message);
//		return "Message Published";
//	}
//
//	public String send(CustomerInvoiceMessage message, String queueName) {
//		rabbitTemplate.convertAndSend(RabbitMqConstants.ADOPT_EXCHANGE, queueName, message);
//		//log.info("Send msg  " + message);
//		return "Message Published";
//	}
//
//
//	public String send(Integer message, String queueName) {
//		rabbitTemplate.convertAndSend(RabbitMqConstants.ADOPT_EXCHANGE,queueName,message);
//		log.info("Send msg" + message);
//		return "Message Published";
//	}
//	public String send(PostPaidTrailInvoiceMessage message, String queueName) {
//		rabbitTemplate.convertAndSend(RabbitMqConstants.ADOPT_EXCHANGE, queueName, message);
//		log.info("Send msg  " + message);
//		return "Message Published";
//	}
//
//	public String send(UpdateCustplanMappingMessage message, String queueName) {
//		rabbitTemplate.convertAndSend(RabbitMqConstants.ADOPT_EXCHANGE, queueName, message);
//		log.info("Send msg  " + message);
//		return "Message Published";
//	}
//	public String send(CreditDocIdsMessages message, String queueName) {
//		rabbitTemplate.convertAndSend(RabbitMqConstants.ADOPT_EXCHANGE, queueName, message);
//		log.info("Send msg  " + message);
//		return "Message Published";
//	}
//	public String send(ListOfCreditDocForBatch message, String queueName) {
//		rabbitTemplate.convertAndSend(RabbitMqConstants.ADOPT_EXCHANGE, queueName, message);
//		log.info("Send msg  " + message);
//		return "Message Published";
//	}
//	public String send(CreditDebitDocMessage message, String queueName) {
//		rabbitTemplate.convertAndSend(RabbitMqConstants.ADOPT_EXCHANGE, queueName, message);
//		log.info("Send msg  " + message);
//		return "Message Published";
//	}
//
//	public String send(BudPayPaymentMessage message, String queueName) {
//		rabbitTemplate.convertAndSend(RabbitMqConstants.ADOPT_EXCHANGE, queueName, message);
//		log.info("Send msg  " + message);
//		return "Message Published";
//	}
//
//	public String send(CustPlanMappingStatusMessage message, String queueName) {
//		rabbitTemplate.convertAndSend(RabbitMqConstants.ADOPT_EXCHANGE, queueName, message);
//		log.info("Send msg  " + message);
//		return "Message Published";
//	}
//
//	public String send(UpdateCprMessage message, String queueName)
//	{
//		rabbitTemplate.convertAndSend(RabbitMqConstants.ADOPT_EXCHANGE, queueName, message);
//		//log.info("Send msg  "+ message);
//		return "Message Published";
//	}
//
//
//	public String send(UpdateInvoiceNumberMessage message, String queueName)
//	{
//		rabbitTemplate.convertAndSend(RabbitMqConstants.ADOPT_EXCHANGE, queueName, message);
//		//log.info("Send msg  "+ message);
//		return "Message Published";
//	}
//
//}
