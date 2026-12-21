# Baranwal Bandhan - Matrimonial Platform Documentation

## 1. PROJECT OVERVIEW

**Project Name:** Baranwal Bandhan Matrimonial Platform  
**Technology Stack:** Spring Boot 3.5.13, Java 21, PostgreSQL, JWT Authentication, Razorpay Payment Gateway  
**Architecture:** RESTful API with layered architecture (Controller → Service → Repository)

---

## 2. DATABASE DETAILS

### Database Configuration
- **Database:** PostgreSQL
- **Database Name:** matrimony_db
- **Host:** localhost:5432
- **Username:** postgres
- **Password:** postgres
- **Hibernate DDL:** update (auto-creates/updates tables)

### Database Tables & Schema

#### 2.1 USERS Table
```sql
- id (BIGINT, PRIMARY KEY, AUTO_INCREMENT)
- name (VARCHAR)
- email (VARCHAR, UNIQUE)
- phone (VARCHAR)
- password (VARCHAR, encrypted)
- role (VARCHAR) -- ADMIN / USER
- is_premium (BOOLEAN)
- is_active (BOOLEAN)
```

#### 2.2 PROFILE Table
```sql
- id (BIGINT, PRIMARY KEY, AUTO_INCREMENT)
- age (INT) -- Min: 18, Max: 60
- gender (VARCHAR, NOT NULL)
- profession (VARCHAR, NOT NULL)
- city (VARCHAR, NOT NULL)
- bio (TEXT)
- user_id (BIGINT, FOREIGN KEY → users.id, ONE-TO-ONE)
```

#### 2.3 SUBSCRIPTION Table
```sql
- id (BIGINT, PRIMARY KEY, AUTO_INCREMENT)
- email (VARCHAR)
- start_date (TIMESTAMP)
- end_date (TIMESTAMP)
- plan (VARCHAR) -- MONTHLY / YEARLY
- active (BOOLEAN)
```

#### 2.4 NOTIFICATION Table
```sql
- id (BIGINT, PRIMARY KEY, AUTO_INCREMENT)
- message (TEXT)
- recipient_email (VARCHAR)
- is_read (BOOLEAN, DEFAULT: false)
- created_at (TIMESTAMP)
- type (VARCHAR) -- GENERAL / SUBSCRIPTION_REMINDER
```

#### 2.5 CONTACT_VIEW_LOG Table
```sql
- id (BIGINT, PRIMARY KEY, AUTO_INCREMENT)
- viewer_email (VARCHAR)
- target_email (VARCHAR)
- viewed_at (TIMESTAMP)
```

---

## 3. API SPECIFICATIONS

### Base URL: `http://localhost:8080`

### 3.1 AUTHENTICATION APIs (`/api/auth`)

#### 3.1.1 Register User
- **Endpoint:** `POST /api/auth/register`
- **Access:** Public
- **Request Body:**
```json
{
  "name": "John Doe",
  "email": "john@example.com",
  "phone": "9876543210",
  "password": "password123"
}
```
- **Response:** `"User registered successfully"`
- **Side Effects:** 
  - Creates user with role=USER, isPremium=false
  - Sends notification to admin

#### 3.1.2 Login
- **Endpoint:** `POST /api/auth/login`
- **Access:** Public
- **Request Body:**
```json
{
  "email": "john@example.com",
  "password": "password123"
}
```
- **Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
}
```

#### 3.1.3 Get Current User
- **Endpoint:** `GET /api/auth/me`
- **Access:** Authenticated
- **Headers:** `Authorization: Bearer <token>`
- **Response:** User object

#### 3.1.4 Change Password
- **Endpoint:** `PUT /api/auth/change-password`
- **Access:** Authenticated
- **Headers:** `Authorization: Bearer <token>`
- **Request Body:**
```json
{
  "oldPassword": "oldpass123",
  "newPassword": "newpass123"
}
```
- **Response:** `"Password updated successfully"`

---

### 3.2 PROFILE APIs (`/api/profiles`)

#### 3.2.1 Create Profile
- **Endpoint:** `POST /api/profiles`
- **Access:** Authenticated
- **Headers:** `Authorization: Bearer <token>`
- **Request Body:**
```json
{
  "age": 25,
  "gender": "Male",
  "profession": "Software Engineer",
  "city": "Mumbai",
  "bio": "Looking for a life partner"
}
```
- **Response:** `"Profile created successfully"`

#### 3.2.2 Get All Profiles
- **Endpoint:** `GET /api/profiles`
- **Access:** Public
- **Response:** Array of Profile objects

#### 3.2.3 Get Profile by ID
- **Endpoint:** `GET /api/profiles/{id}`
- **Access:** Public
- **Response:** Profile object

#### 3.2.4 Get My Profile
- **Endpoint:** `GET /api/profiles/me`
- **Access:** Authenticated
- **Headers:** `Authorization: Bearer <token>`
- **Response:** Profile object

#### 3.2.5 Update My Profile
- **Endpoint:** `PUT /api/profiles/me`
- **Access:** Authenticated
- **Headers:** `Authorization: Bearer <token>`
- **Request Body:** Same as Create Profile
- **Response:** `"Profile updated successfully"`

#### 3.2.6 Delete My Profile
- **Endpoint:** `DELETE /api/profiles/me`
- **Access:** Authenticated
- **Headers:** `Authorization: Bearer <token>`
- **Response:** `"Profile deleted successfully"`

#### 3.2.7 Search Profiles
- **Endpoint:** `GET /api/profiles/search?city={city}`
- **Access:** Public
- **Query Params:** `city` (optional)
- **Response:** Array of filtered Profile objects

#### 3.2.8 Get Contact Details (Premium Feature)
- **Endpoint:** `GET /api/profiles/{id}/contact`
- **Access:** Authenticated
- **Headers:** `Authorization: Bearer <token>`
- **Response:**
```json
{
  "phone": "9876543210"  // Real number if premium, else admin number
}
```
- **Business Logic:**
  - If user is premium: Returns actual contact, logs view
  - If user is not premium: Returns admin number (9999999999), notifies admin

#### 3.2.9 Get Profiles with Pagination
- **Endpoint:** `GET /api/profiles?page={page}&size={size}`
- **Access:** Public
- **Query Params:** `page` (int), `size` (int)
- **Response:** Paginated Profile objects

---

### 3.3 SUBSCRIPTION APIs (`/api/subscription`)

#### 3.3.1 Buy Subscription
- **Endpoint:** `POST /api/subscription/buy?plan={plan}`
- **Access:** Authenticated
- **Headers:** `Authorization: Bearer <token>`
- **Query Params:** `plan` (MONTHLY / YEARLY)
- **Response:** `"Subscription activated"`
- **Side Effects:**
  - Creates subscription record
  - Sets user.isPremium = true
  - MONTHLY: +1 month validity
  - YEARLY: +1 year validity

#### 3.3.2 Get My Subscription
- **Endpoint:** `GET /api/subscription/me`
- **Access:** Authenticated
- **Headers:** `Authorization: Bearer <token>`
- **Response:** Subscription object

---

### 3.4 PAYMENT APIs (`/api/payment`)

#### 3.4.1 Create Razorpay Order
- **Endpoint:** `POST /api/payment/create-order?amount={amount}`
- **Access:** Public
- **Query Params:** `amount` (int, in INR)
- **Response:**
```json
{
  "orderId": "order_xyz123",
  "amount": 50000  // in paise
}
```

#### 3.4.2 Verify Payment & Activate Subscription
- **Endpoint:** `POST /api/payment/verify`
- **Access:** Authenticated
- **Headers:** `Authorization: Bearer <token>`
- **Query Params:**
  - `orderId` (string)
  - `paymentId` (string)
  - `signature` (string)
  - `plan` (MONTHLY / YEARLY)
- **Response:** `"Subscription activated"`
- **Flow:**
  1. Verifies Razorpay signature
  2. Activates subscription
  3. Updates user premium status

---

### 3.5 NOTIFICATION APIs (`/api/notifications`)

#### 3.5.1 Get My Notifications
- **Endpoint:** `GET /api/notifications`
- **Access:** Authenticated
- **Headers:** `Authorization: Bearer <token>`
- **Response:** Array of Notification objects (sorted by createdAt DESC)

#### 3.5.2 Mark Notification as Read
- **Endpoint:** `PUT /api/notifications/{id}/read`
- **Access:** Authenticated
- **Headers:** `Authorization: Bearer <token>`
- **Response:** `"Marked as read"`

---

### 3.6 ADMIN APIs (`/api/admin`)

**Note:** All admin APIs require `admin@gmail.com` email in JWT token

#### 3.6.1 Get All Users
- **Endpoint:** `GET /api/admin/users`
- **Access:** Admin only
- **Headers:** `Authorization: Bearer <token>`
- **Response:** Array of User objects

#### 3.6.2 Activate User
- **Endpoint:** `PUT /api/admin/users/{id}/activate`
- **Access:** Admin only
- **Headers:** `Authorization: Bearer <token>`
- **Response:** `"User activated"`

#### 3.6.3 Deactivate User
- **Endpoint:** `PUT /api/admin/users/{id}/deactivate`
- **Access:** Admin only
- **Headers:** `Authorization: Bearer <token>`
- **Response:** `"User deactivated"`

#### 3.6.4 Make User Premium
- **Endpoint:** `PUT /api/admin/users/{id}/premium`
- **Access:** Admin only
- **Headers:** `Authorization: Bearer <token>`
- **Response:** `"User upgraded to premium"`

#### 3.6.5 Remove Premium
- **Endpoint:** `DELETE /api/admin/users/{id}/premium`
- **Access:** Admin only
- **Headers:** `Authorization: Bearer <token>`
- **Response:** `"Premium removed"`

#### 3.6.6 Get All Contact View Logs
- **Endpoint:** `GET /api/admin/logs`
- **Access:** Admin only
- **Headers:** `Authorization: Bearer <token>`
- **Response:** Array of ContactViewLog objects

---

## 4. FUNCTIONALITY LIST

### 4.1 User Management
- User registration with email validation
- Secure login with JWT token generation
- Password encryption using BCrypt
- Change password functionality
- User activation/deactivation by admin
- Role-based access control (USER/ADMIN)

### 4.2 Profile Management
- Create matrimonial profile with validations
- Update profile information
- Delete profile
- View own profile
- Search profiles by city
- View all profiles with pagination
- Age validation (18-60 years)

### 4.3 Subscription & Premium Features
- Two subscription plans: MONTHLY and YEARLY
- Premium user identification
- Automatic subscription expiry handling
- Premium users can view real contact details
- Non-premium users see admin contact number

### 4.4 Payment Integration
- Razorpay payment gateway integration
- Order creation
- Payment signature verification
- Automatic subscription activation on successful payment

### 4.5 Notification System
- Real-time notifications via WebSocket
- Notification types: GENERAL, SUBSCRIPTION_REMINDER
- Mark notifications as read
- Admin notifications for:
  - New user registrations
  - Contact view attempts by non-premium users
  - Subscription expirations

### 4.6 Contact View Tracking
- Log all contact views by premium users
- Track viewer and target user details
- Timestamp of contact views
- Admin can view all logs

### 4.7 Scheduled Tasks
- **Daily Midnight (00:00):** Expire subscriptions
  - Deactivates expired subscriptions
  - Removes premium status from users
  - Notifies user and admin
- **Daily 9 AM:** Subscription expiry reminders
  - Notifies users 1 day before expiry

### 4.8 Security Features
- JWT-based authentication
- Password encryption
- CORS configuration
- Role-based authorization
- Token validation on protected endpoints

### 4.9 Admin Features
- View all users
- Activate/deactivate users
- Grant/revoke premium access
- View contact view logs
- Receive notifications for platform activities

---

## 5. PROJECT & API FLOWS

### 5.1 User Registration & Login Flow
```
1. User → POST /api/auth/register
   ↓
2. System validates email uniqueness
   ↓
3. Password encrypted with BCrypt
   ↓
4. User created with role=USER, isPremium=false
   ↓
5. Notification sent to admin
   ↓
6. Response: "User registered successfully"

7. User → POST /api/auth/login
   ↓
8. System validates credentials
   ↓
9. JWT token generated
   ↓
10. Response: { "token": "..." }
```

### 5.2 Profile Creation Flow
```
1. User → POST /api/profiles (with JWT token)
   ↓
2. System extracts email from JWT
   ↓
3. Validates user exists
   ↓
4. Validates profile data (age 18-60, required fields)
   ↓
5. Creates profile linked to user
   ↓
6. Response: "Profile created successfully"
```

### 5.3 Contact View Flow (Premium Feature)
```
1. User → GET /api/profiles/{id}/contact (with JWT token)
   ↓
2. System extracts viewer email from JWT
   ↓
3. Fetches target profile
   ↓
4. Checks if viewer is premium
   ↓
5a. IF PREMIUM:
    - Logs contact view (viewer, target, timestamp)
    - Returns real phone number
   ↓
5b. IF NOT PREMIUM:
    - Sends notification to admin
    - Returns admin number (9999999999)
```

### 5.4 Subscription Purchase Flow (with Payment)
```
1. User → POST /api/payment/create-order?amount=500
   ↓
2. System creates Razorpay order
   ↓
3. Response: { "orderId": "...", "amount": 50000 }
   ↓
4. Frontend integrates Razorpay checkout
   ↓
5. User completes payment
   ↓
6. Frontend → POST /api/payment/verify (with payment details + plan)
   ↓
7. System verifies Razorpay signature
   ↓
8. Creates subscription record
   ↓
9. Sets user.isPremium = true
   ↓
10. Response: "Subscription activated"
```

### 5.5 Subscription Expiry Flow (Automated)
```
DAILY AT MIDNIGHT (00:00):
1. Scheduler finds expired subscriptions
   ↓
2. For each expired subscription:
   - Set subscription.active = false
   - Set user.isPremium = false
   - Notify user: "Your subscription has expired"
   - Notify admin: "Subscription expired for user: {email}"

DAILY AT 9 AM:
1. Scheduler finds subscriptions expiring tomorrow
   ↓
2. Send reminder notification to users
```

### 5.6 Admin User Management Flow
```
1. Admin → GET /api/admin/users (with admin JWT)
   ↓
2. System validates admin role (email = admin@gmail.com)
   ↓
3. Returns all users
   ↓
4. Admin → PUT /api/admin/users/{id}/premium
   ↓
5. System sets user.isPremium = true
   ↓
6. Response: "User upgraded to premium"
```

### 5.7 Notification Flow (Real-time)
```
1. System event occurs (e.g., new registration)
   ↓
2. NotificationService.createNotification() called
   ↓
3. Notification saved to database
   ↓
4. WebSocket message sent to /topic/notifications/{email}
   ↓
5. Frontend receives real-time notification
   ↓
6. User → GET /api/notifications (to fetch all)
   ↓
7. User → PUT /api/notifications/{id}/read
```

### 5.8 Profile Search Flow
```
1. User → GET /api/profiles/search?city=Mumbai
   ↓
2. System queries profiles by city (case-insensitive)
   ↓
3. Returns matching profiles
   ↓
4. If no city param, returns all profiles
```

---

## 6. SECURITY CONFIGURATION

### JWT Configuration
- **Secret Key:** Configured in JwtUtil
- **Token Expiration:** Configurable
- **Token Format:** Bearer <token>
- **Extraction:** From Authorization header

### Password Security
- **Encoding:** BCrypt with default strength
- **Minimum Length:** 6 characters
- **Storage:** Encrypted in database

### CORS Configuration
- Configured in CorsConfig.java
- Allows cross-origin requests

### WebSocket Configuration
- Endpoint: `/ws`
- Message broker: `/topic`
- Application destination prefix: `/app`

---

## 7. EXTERNAL INTEGRATIONS

### Razorpay Payment Gateway
- **Key:** Configured in application.properties
- **Secret:** Configured in application.properties
- **Currency:** INR
- **Amount:** In paise (multiply by 100)

### WebSocket (STOMP)
- Real-time notification delivery
- Topic-based messaging
- Per-user notification channels

---

## 8. ERROR HANDLING

### Global Exception Handler
- Handles RuntimeException
- Returns appropriate HTTP status codes
- Provides error messages

### Common Exceptions
- "User not found"
- "Profile not found"
- "Email already exists"
- "Invalid password"
- "Unauthorized: Admin only"
- "Payment verification failed"
- "No active subscription"

---

## 9. SWAGGER/API DOCUMENTATION

- **Swagger UI:** Configured via SwaggerConfig.java
- **Access URL:** `http://localhost:8080/swagger-ui.html`
- **OpenAPI Spec:** Available at `/v3/api-docs`

---

## 10. DEPLOYMENT NOTES

### Prerequisites
- Java 21
- PostgreSQL database
- Maven
- Razorpay account (for payment integration)

### Configuration Steps
1. Update `application.properties` with database credentials
2. Add Razorpay key and secret
3. Run `mvn clean install`
4. Start application: `mvn spring-boot:run`
5. Access at `http://localhost:8080`

### Database Setup
- Database auto-creates on first run (ddl-auto=update)
- Create admin user manually with email: admin@gmail.com

---

## 11. FUTURE ENHANCEMENTS

- Email verification on registration
- Forgot password functionality
- Profile photo upload
- Advanced search filters (age, profession, etc.)
- Match recommendations
- Chat functionality between matched users
- Mobile app integration
- Social media login
- Payment history tracking
- Refund management
