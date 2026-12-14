package com.serey.karpiaelearningapi.contact.service

import com.serey.karpiaelearningapi.contact.dto.request.ContactRequest
import org.springframework.beans.factory.annotation.Value
import org.springframework.mail.SimpleMailMessage
import org.springframework.mail.javamail.JavaMailSender
import org.springframework.stereotype.Service

@Service
class ContactService(
    private val mailSender: JavaMailSender,
    @Value("\${spring.mail.username}")
    private val adminEmail: String,
) {
    fun sendContactMessage(request: ContactRequest) {
        val mailMessage = SimpleMailMessage().apply {
            from = adminEmail
            setTo(adminEmail)
            subject = "KarPia Contact Us: ${request.subject}"
            text = """
                You have received a new contact message from KarPia
                Full Name: ${request.fullName}
                Email: ${request.email},
                Subject: ${request.subject}
                Message: ${request.message}
            """.trimIndent()
            setReplyTo(request.email)
        }
        mailSender.send(mailMessage)
    }
}