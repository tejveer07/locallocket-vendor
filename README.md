🛒 LocalLocket – Multi-Vendor Grocery Delivery Platform

LocalLocket is a multi-vendor grocery delivery platform that connects users with nearby local vendors through a unified system.
The project consists of a User-facing Android app and Vendor management capabilities backed by REST APIs.

The focus of this project is on Android development, clean app architecture, and reliable client–server communication.

🚀 Features

🏪 Vendor App Features

Vendor-specific product catalog management

Add, update, and remove products

Manage stock availability

View incoming orders from users

Update order status through backend APIs

Secure vendor authentication

Vendor functionality is handled via backend services and APIs and can be extended to a dedicated vendor app or dashboard.

🧩 Tech Stack
📱 Android (User/Vendor App)

Language: Kotlin

UI: Jetpack Compose

Architecture: Modular design with clear separation of UI and data layers

Networking: REST API integration

🌐 Backend

Framework: Springboot

APIs: RESTful APIs for users, vendors, products, carts, and orders

Authentication: Token-based authentication

Database: PostgreSQL

🏗️ System Architecture

Android app handles user interface and API consumption

Backend services handle business logic, authentication, and role-based access

PostgreSQL stores user, vendor, product, and order data

Vendor and user flows are isolated through role-based APIs

🔄 Core Workflows
User Flow

User logs in via Android app

App fetches vendors and products using REST APIs

User browses products vendor-wise

User adds items to cart and places an order

Order status is updated and reflected in the app

Vendor Flow

Vendor authenticates via backend

Vendor manages product listings and stock

Vendor receives user orders

Vendor updates order status

Updated order status is reflected to the user

📌 Key Learnings

Designing multi-vendor e-commerce systems

Android app development using Kotlin and Jetpack Compose

Structuring role-based backend APIs (User vs Vendor)

Handling concurrent user requests

End-to-end client–server integration

🧪 Future Enhancements

Dedicated Android app for vendors

Vendor analytics dashboard

Push notifications for order updates

Payment gateway integration

Location-based vendor discovery

👨‍💻 Author

Tejveer Singh Rajput

GitHub: https://github.com/tejveer07

LinkedIn: https://linkedin.com/in/tejveer07

⭐ Project Highlights

LocalLocket demonstrates:

Practical Android development skills

Understanding of real-world e-commerce workflows

Experience building multi-role applications

Clean separation between frontend and backend systems
