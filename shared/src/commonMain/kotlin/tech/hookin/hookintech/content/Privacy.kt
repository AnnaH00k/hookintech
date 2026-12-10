package tech.hookin.hookintech.content

/** A heading with the text below it. */
class Passage(val title: String, val text: String)

object Privacy {
    const val TITLE = "Datasecurity"
    const val CONTACT = "Email: ${Company.EMAIL}"

    val passages = listOf(
        Passage(
            "Privacy Policy",
            "This Privacy Policy describes how ${Company.name} collects, uses, and protects the personal information you provide when visiting our website.",
        ),
        Passage(
            "What information do we collect?",
            "When you visit our website, we may collect certain information automatically, including your IP address, browser type, operating system, and browsing behavior. Aditionally if you choose to contact us or submit a form, we may collect your name, email address, and any other information you provide voluntarily.",
        ),
        Passage(
            "Use of Information",
            "The information we collect is used solely for internal purposes, such as website analytics, communication with visitors, and improving user experience. We do not sell or share your personal information with third parties for marketing purposes.",
        ),
        Passage(
            "Data Security",
            "We employ industry-standard security measures to safeguard your personal information, including encryption, firewalls, and secure servers. However, please note that no method of transmission over the internet or electronic storage is 100% secure.",
        ),
        Passage(
            "Cookies and Tracking",
            "We may use cookies and other tracking technologies to enhance your browsing experience and collect information about website traffic and usage. You can choose to disable cookies through your browser settings if you prefer not to be tracked.",
        ),
        Passage(
            "Third-party Services",
            "We may use third-party services, such as Google Analytics, to collect and analyze data about website traffic and usage. These services may have their own privacy policies and terms of service.",
        ),
        Passage(
            "User Rights",
            "You have the right to access, correct, or delete your personal information. If you have any questions or concerns about your data, please contact us using the information provided below.",
        ),
        Passage(
            "Legal Compliance",
            "We comply with applicable data protection laws and regulations, including the General Data Protection Regulation (GDPR) and the California Consumer Privacy Act (CCPA).",
        ),
        Passage(
            "Updates to Policy",
            "This Privacy Policy may be updated periodically to reflect changes in our practices. The last update was made on 30.03.2024.",
        ),
        Passage(
            "Contact Information",
            "If you have any questions or concerns about our privacy practices, please contact us at:",
        ),
    )
}

object PageOverview {
    val title = "Overview of all ${Page.listed.size} Pages"
    const val INTRO = "Here you can find all the pages we have created so far."
}
