# Alumni Connect Portal

A professional final-year college resume project that connects students and verified alumni of the college. Students can request mentorship, explore placement postings, review career insights in the social feed, and chat in real-time. Alumni can post job openings, publish career/interview guidance, and accept mentorship requests.

---

## 📂 Folder Structure

```
final/
├── backend/
│   ├── pom.xml
│   ├── src/
│   │   └── main/
│   │       ├── java/com/alumniconnect/
│   │       │   ├── AlumniConnectApplication.java
│   │       │   ├── config/             # Database seeding & WebMvc config
│   │       │   ├── controller/         # REST APIs
│   │       │   ├── dto/                # Request & Response payload schemas
│   │       │   ├── entity/             # JPA entity tables
│   │       │   ├── exception/          # Custom exceptions & global handler
│   │       │   ├── repository/         # Spring Data JPA MySQL interfaces
│   │       │   ├── security/           # JWT, UserDetails & WebSecurity
│   │       │   └── websocket/          # WS Handler & configs
│   │       └── resources/
│   │           ├── application.properties
│   │           └── static/             # Compiled and synchronized HTML/CSS/JS frontend files
└── frontend/                           # Core HTML/CSS/JS frontend files
```

---

## 🛠️ Tech Stack
* **Java 21**
* **Spring Boot 3.2.0**
* **Spring Security & JWT Authentication**
* **Spring Data JPA & Hibernate**
* **Spring WebSocket**
* **MySQL Database**
* **Maven**
* **Vanilla HTML, CSS, JavaScript**

---

## 🚀 Setup & Launch Instructions

### Prerequisites
* **Java SDK 21** installed.
* **Apache Maven** installed.
* **MySQL Server** running locally.

### Step 1: Initialize Database
Login to your MySQL terminal or workbench and create the database schema:
```sql
CREATE DATABASE alumni_connect;
```
*(Verify that credentials match in `backend/src/main/resources/application.properties`)*:
* **Username**: `root`
* **Password**: `santhosh`

### Step 2: Compile & Run the Backend
Navigate to the `backend/` folder and run the Maven compile & run command:
```bash
cd backend
mvn spring-boot:run
```
Tomcat will compile 63 source files, automatically migrate the MySQL tables via Hibernate, seed mock records, and host the web server on:
👉 **[http://localhost:8081](http://localhost:8081)**

---

## 🔑 Seeding Account Credentials
On start, the database is auto-populated with mock data. You can log in immediately using:

* **System Admin**:
  * **Email**: `admin@college.edu`
  * **Password**: `admin123`
* **Student User**:
  * **Email**: `student1@college.edu`
  * **Password**: `pass123`
* **Alumni User** (Approved):
  * **Email**: `alumni1@gmail.com`
  * **Password**: `pass123`

---

## 📡 REST API Endpoint Documentation

### 1. Authentication Modules
* **Student Register**: `POST /students/register`
  * Body: `StudentRequest` (JSON)
* **Student Login**: `POST /students/login`
  * Body: `LoginRequest` (JSON)
  * Returns: `AuthResponse` (token, role, id, name, department)
* **Alumni Register**: `POST /alumni/register` (creates user in PENDING status)
  * Body: `AlumniRequest` (JSON)
* **Alumni Login**: `POST /alumni/login`
  * Body: `LoginRequest` (JSON)
* **Admin Login**: `POST /admin/login`
  * Body: `LoginRequest` (JSON)

### 2. Search & Filter
* **Query Approved Alumni**: `GET /alumni?keyword={keyword}&sortBy={sort}`
  * Parameters:
    * `keyword` (Optional): String keyword matches name, company, skills, or batch.
    * `sortBy` (Optional): `name` (Alphabetical), `newest` (ID Descending), `experience` (Work duration).
  * *Note: Students only see APPROVED status alumni.*

### 3. Connection & Follow Requests
* **Send request**: `POST /requests/send`
  * Body: `{ "studentId": Long, "alumniId": Long }`
* **Accept request**: `PUT /requests/accept/{id}` (unlocks chat connection)
* **Reject request**: `PUT /requests/reject/{id}`
* **Block request**: `PUT /requests/block/{id}`
* **Student requests list**: `GET /requests/student/{studentId}`
* **Alumni requests list**: `GET /requests/alumni/{alumniId}`

### 4. Career Insights Feed
* **List Posts**: `GET /posts`
* **Publish Insight**: `POST /posts?alumniId={alumniId}`
  * Body: `{ "content": String, "postType": String, "imageUrl": String }`
* **Like/Unlike**: `POST /posts/{postId}/like?userId={userId}&userRole={userRole}`
* **Post Comments list**: `GET /posts/{postId}/comments`
* **Create Comment**: `POST /posts/{postId}/comments?commenterId={id}&commenterName={name}&commenterRole={role}`
  * Body: `{ "content": String }`

### 5. Placements & Job Postings
* **Browse Placements**: `GET /placements`
* **Create Job Post**: `POST /placements?alumniId={alumniId}`
  * Body: `{ "company": String, "role": String, "packageAmount": String, "deadline": String, "description": String }`

### 6. WebSocket 1-to-1 Chat
* **WebSocket URL**: `ws://localhost:8081/ws-chat?userId={currentUserId}`
* **Retrieve Chatrooms list**: `GET /chat/rooms?userId={userId}&role={userRole}`
* **Load chat history**: `GET /chat/rooms/{roomId}/messages`
* **Mark as Read**: `POST /chat/rooms/{roomId}/seen?recipientId={recipientId}`

### 7. Campus Events & Notifications
* **Get user notifications**: `GET /notifications?userId={userId}&role={userRole}`
* **Mark all notifications as read**: `POST /notifications/mark-all-read?userId={userId}&role={userRole}`
* **Get Events list**: `GET /events`
* **Create Event (Admin)**: `POST /admin/events`

### 8. Admin Moderation Mappings
* **Dashboard stats**: `GET /admin/stats` (Total students, alumni, posts, jobs, events)
* **Verify Alumni account**: `PUT /admin/verify/{alumniId}?status={APPROVED/REJECTED}`
* **Delete Student**: `DELETE /admin/students/{studentId}`
* **Delete Alumni**: `DELETE /admin/alumni/{alumniId}`
