package com.alumniconnect.config;

import com.alumniconnect.entity.*;
import com.alumniconnect.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private final StudentRepository studentRepository;
    private final AlumniRepository alumniRepository;
    private final AdminRepository adminRepository;
    private final PostRepository postRepository;
    private final CommentRepository commentRepository;
    private final PostLikeRepository postLikeRepository;
    private final JobPostRepository jobPostRepository;
    private final MentorshipRequestRepository requestRepository;
    private final NotificationRepository notificationRepository;
    private final EventRepository eventRepository;
    private final ChatRoomRepository chatRoomRepository;
    private final MessageRepository messageRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(StudentRepository studentRepository,
                           AlumniRepository alumniRepository,
                           AdminRepository adminRepository,
                           PostRepository postRepository,
                           CommentRepository commentRepository,
                           PostLikeRepository postLikeRepository,
                           JobPostRepository jobPostRepository,
                           MentorshipRequestRepository requestRepository,
                           NotificationRepository notificationRepository,
                           EventRepository eventRepository,
                           ChatRoomRepository chatRoomRepository,
                           MessageRepository messageRepository,
                           PasswordEncoder passwordEncoder) {
        this.studentRepository = studentRepository;
        this.alumniRepository = alumniRepository;
        this.adminRepository = adminRepository;
        this.postRepository = postRepository;
        this.commentRepository = commentRepository;
        this.postLikeRepository = postLikeRepository;
        this.jobPostRepository = jobPostRepository;
        this.requestRepository = requestRepository;
        this.notificationRepository = notificationRepository;
        this.eventRepository = eventRepository;
        this.chatRoomRepository = chatRoomRepository;
        this.messageRepository = messageRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) throws Exception {
        // Clear all tables to wipe out any old plain text credentials
        System.out.println("Purging old database records to apply BCrypt password updates...");
        
        commentRepository.deleteAll();
        postLikeRepository.deleteAll();
        postRepository.deleteAll();
        jobPostRepository.deleteAll();
        messageRepository.deleteAll();
        chatRoomRepository.deleteAll();
        requestRepository.deleteAll();
        notificationRepository.deleteAll();
        eventRepository.deleteAll();
        
        studentRepository.deleteAll();
        alumniRepository.deleteAll();
        adminRepository.deleteAll();

        // 1. Initialize Admin
        Admin admin = new Admin();
        admin.setName("Admin User");
        admin.setEmail("admin@college.edu");
        admin.setPassword(passwordEncoder.encode("admin123"));
        adminRepository.save(admin);
        System.out.println("Dummy Admin initialized (email: admin@college.edu, password: admin123)");

        // 2. Initialize 20 Students
        List<Student> students = new ArrayList<>();
        String[] depts = {"CSE", "ECE", "EEE", "MECH", "CIVIL", "IT", "AIDS"};
        String[] studentNames = {
            "Arun Kumar", "Bala Murugan", "Divya Dharshini", "Hari Haran", "Indhuja",
            "Jayakumar", "Karthik Raja", "Lavanya", "Manoj Kumar", "Nandhini",
            "Pradeep", "Ramya", "Sanjay", "Tamil Selvi", "Vikram",
            "Yuvraj", "Deepika", "Ganesh", "Pavithra", "Santhosh"
        };

        for (int i = 0; i < 20; i++) {
            Student student = new Student();
            student.setName(studentNames[i]);
            student.setEmail("student" + (i + 1) + "@college.edu");
            student.setPassword(passwordEncoder.encode("pass123"));
            student.setDepartment(depts[i % depts.length]);
            student.setYear(String.valueOf((i % 4) + 1));
            student.setPhone("98765432" + String.format("%02d", i + 1));
            student.setAvatar("");
            student.setSkills(i % 2 == 0 ? "Java, Python, SQL" : "HTML, CSS, React");
            student.setAbout("Passionate student of batch " + (2023 + (i % 4)) + " interested in technology.");
            students.add(student);
        }
        students = studentRepository.saveAll(students);
        System.out.println("20 Real Students initialized successfully!");

        // 3. Initialize 20 Alumni
        List<Alumni> alumniList = new ArrayList<>();
        String[] companies = {"TCS", "Infosys", "Zoho", "Accenture", "Wipro", "Capgemini", "Cognizant", "HCL", "IBM", "Tech Mahindra", "Oracle", "LTIMindtree"};
        String[] designations = {"Software Engineer", "Systems Engineer", "Project Engineer", "Product Manager", "Associate Software Engineer", "Quality Analyst", "Data Analyst"};
        String[] skillsList = {
            "Java, Spring Boot, SQL",
            "Python, AWS, React",
            "HTML, CSS, Angular",
            "C++, Data Structures, Algorithms",
            "Cloud Architecture, DevOps, AWS",
            "Machine Learning, Python, TensorFlow"
        };
        String[] alumniNames = {
            "Santhosh Kumar", "Priya Venkatesh", "Rajesh Sundaram", "Aishwarya Ramesh", "Vijay Chandrasekhar",
            "Swetha Srinivasan", "Naveen Balaji", "Sandhya Murali", "Saravanan Palanisamy", "Keerthana Ravichandran",
            "Logeshwaran Anbazhagan", "Preethi Gunasekaran", "Dinesh Karthik", "Meenakshi Subramanian", "Aditya Krishnan",
            "Kavitha Ranganathan", "Arvind Swaminathan", "Shalini Devendran", "Hari Prasath", "Janani Sridhar"
        };

        for (int i = 0; i < 20; i++) {
            Alumni alumni = new Alumni();
            alumni.setName(alumniNames[i]);
            alumni.setEmail("alumni" + (i + 1) + "@gmail.com");
            alumni.setPassword(passwordEncoder.encode("pass123"));
            alumni.setDepartment(depts[i % depts.length]);
            alumni.setBatch(String.valueOf(2018 + (i % 6)));
            alumni.setCompany(companies[i % companies.length]);
            alumni.setDesignation(designations[i % designations.length]);
            alumni.setExperience((i % 8) + 1 + " years");
            alumni.setPhone("91234567" + String.format("%02d", i + 1));
            alumni.setAvatar("");
            alumni.setLinkedin("https://linkedin.com/in/alumni" + (i + 1));
            alumni.setAchievements("Awarded Best Performer at " + companies[i % companies.length]);
            alumni.setStatus("APPROVED"); // All approved by default
            alumni.setSkills(skillsList[i % skillsList.length]);
            alumni.setAbout("Professional working as a " + designations[i % designations.length] + " at " + companies[i % companies.length] + ".");
            alumniList.add(alumni);
        }
        alumniList = alumniRepository.saveAll(alumniList);
        System.out.println("20 Real Alumni initialized successfully!");

        // 4. Initialize sample Feed Posts & Comments
        if (!alumniList.isEmpty()) {
            Alumni alumni1 = alumniList.stream().filter(a -> "APPROVED".equals(a.getStatus())).findFirst().orElse(alumniList.get(0));
            Alumni alumni2 = alumniList.stream().filter(a -> "APPROVED".equals(a.getStatus()) && !a.getId().equals(alumni1.getId())).findFirst().orElse(alumniList.get(0));

            Post post1 = new Post();
            post1.setAlumni(alumni1);
            post1.setPostType("CAREER_TIP");
            post1.setContent("When preparing for Java interviews, make sure to understand the memory model (JVM, Heap, Garbage Collection) and multi-threading concepts thoroughly. Solid foundations in Java Collections API is also a must!");
            post1.setLikesCount(3);
            post1.setCommentsCount(1);
            post1.setCreatedAt(LocalDateTime.now().minusDays(2));
            postRepository.save(post1);

            Comment comment1 = new Comment();
            comment1.setPost(post1);
            comment1.setCommenterId(students.get(0).getId());
            comment1.setCommenterName(students.get(0).getName());
            comment1.setCommenterRole("STUDENT");
            comment1.setContent("Thanks for the advice! Do you suggest learning Spring Boot alongside?");
            commentRepository.save(comment1);

            Post post2 = new Post();
            post2.setAlumni(alumni2);
            post2.setPostType("INTERVIEW_EXPERIENCE");
            post2.setContent("My interview at Zoho consisted of 5 rounds: 1. Written code screening (basic syntax), 2. Advanced data structures (linked list, tree traversal), 3. Design round (Splitwise backend), 4. Technical interview with panel, 5. General HR match round.");
            post2.setLikesCount(5);
            post2.setCreatedAt(LocalDateTime.now().minusDays(1));
            postRepository.save(post2);

            System.out.println("Sample feed posts and comments seeded!");
        }

        // 5. Initialize sample Job Posts
        if (!alumniList.isEmpty()) {
            Alumni alumni1 = alumniList.stream().filter(a -> "APPROVED".equals(a.getStatus())).findFirst().orElse(alumniList.get(0));

            JobPost job1 = new JobPost();
            job1.setAlumni(alumni1);
            job1.setCompany("Zoho Corporation");
            job1.setRole("Software Developer");
            job1.setPackageAmount("5.5 LPA");
            job1.setDeadline(LocalDate.now().plusDays(10).toString());
            job1.setDescription("Build scalable SaaS products. Involves backend API development and UI updates. Strong algorithm problem-solving is preferred.");
            job1.setEligibility("B.E. CSE/ECE/IT - 2026 Batch");
            job1.setLocation("Chennai, India");
            job1.setExperienceRequired("Fresher");
            job1.setApplyLink("https://zoho.com/careers");
            jobPostRepository.save(job1);

            System.out.println("Sample job listings seeded!");
        }

        // 6. Initialize sample Follow / Mentorship Requests
        if (!students.isEmpty() && !alumniList.isEmpty()) {
            Student student1 = students.get(0);
            Student student2 = students.get(1);
            Alumni alumni1 = alumniList.stream().filter(a -> "APPROVED".equals(a.getStatus())).findFirst().orElse(alumniList.get(0));
            Alumni alumni2 = alumniList.stream().filter(a -> "APPROVED".equals(a.getStatus()) && !a.getId().equals(alumni1.getId())).findFirst().orElse(alumniList.get(0));

            // Accepted connection
            MentorshipRequest req1 = new MentorshipRequest();
            req1.setStudent(student1);
            req1.setAlumni(alumni1);
            req1.setStatus(RequestStatus.ACCEPTED);
            req1.setRequestDate(LocalDate.now().minusDays(5));
            req1.setResponseDate(LocalDate.now().minusDays(4));
            requestRepository.save(req1);

            // Pending request
            MentorshipRequest req2 = new MentorshipRequest();
            req2.setStudent(student1);
            req2.setAlumni(alumni2);
            req2.setStatus(RequestStatus.PENDING);
            req2.setRequestDate(LocalDate.now().minusDays(1));
            requestRepository.save(req2);

            // Accepted connection 2
            MentorshipRequest req3 = new MentorshipRequest();
            req3.setStudent(student2);
            req3.setAlumni(alumni1);
            req3.setStatus(RequestStatus.ACCEPTED);
            req3.setRequestDate(LocalDate.now().minusDays(3));
            req3.setResponseDate(LocalDate.now().minusDays(2));
            requestRepository.save(req3);

            System.out.println("Sample follow requests seeded!");

            // 7. Auto-create ChatRooms & Messages for Accepted requests
            String room1Id = "student_" + student1.getId() + "_alumni_" + alumni1.getId();
            ChatRoom room1 = new ChatRoom(room1Id, student1, alumni1);
            chatRoomRepository.save(room1);

            Message msg1 = new Message();
            msg1.setChatRoom(room1);
            msg1.setSenderId(student1.getId());
            msg1.setSenderRole("STUDENT");
            msg1.setContent("Hello Sir, I wanted to connect with you regarding my Java placement prep. Could you share some advice?");
            msg1.setSeen(true);
            msg1.setTimestamp(LocalDateTime.now().minusDays(4));
            messageRepository.save(msg1);

            Message msg2 = new Message();
            msg2.setChatRoom(room1);
            msg2.setSenderId(alumni1.getId());
            msg2.setSenderRole("ALUMNI");
            msg2.setContent("Hi Student 1! Absolutely. Make sure you cover OOP and collections thoroughly first. Feel free to ping here anytime.");
            msg2.setSeen(false);
            msg2.setTimestamp(LocalDateTime.now().minusDays(3));
            messageRepository.save(msg2);

            String room2Id = "student_" + student2.getId() + "_alumni_" + alumni1.getId();
            ChatRoom room2 = new ChatRoom(room2Id, student2, alumni1);
            chatRoomRepository.save(room2);

            System.out.println("Sample chat rooms and messages seeded!");
        }

        // 8. Initialize sample Notifications
        if (!students.isEmpty() && !alumniList.isEmpty()) {
            Student student1 = students.get(0);
            Alumni alumni1 = alumniList.get(0);

            Notification notif1 = new Notification();
            notif1.setUserId(student1.getId());
            notif1.setUserRole("STUDENT");
            notif1.setTitle("Request Accepted");
            notif1.setMessage("Alumni " + alumni1.getName() + " has accepted your mentorship request. Chat is now unlocked!");
            notif1.setType("FOLLOW_ACCEPT");
            notif1.setRead(false);
            notificationRepository.save(notif1);

            Notification notif2 = new Notification();
            notif2.setUserId(alumni1.getId());
            notif2.setUserRole("ALUMNI");
            notif2.setTitle("New Follower Request");
            notif2.setMessage("Student 2 wants to connect with you for mentorship.");
            notif2.setType("FOLLOW_REQUEST");
            notif2.setRead(false);
            notificationRepository.save(notif2);

            System.out.println("Sample notifications seeded!");
        }

        // 9. Initialize sample Events
        Event event1 = new Event();
        event1.setTitle("Annual Alumni Meet 2026");
        event1.setEventType("ALUMNI_MEET");
        event1.setDate("October 24, 2026 - 10:00 AM");
        event1.setLocation("Main Campus Auditorium");
        event1.setDescription("Annual gathering for all engineering graduates. Networking lunch will be served.");
        eventRepository.save(event1);

        Event event2 = new Event();
        event2.setTitle("Inter-College Hackathon 2026");
        event2.setEventType("HACKATHON");
        event2.setDate("November 12, 2026 - 09:00 AM");
        event2.setLocation("CSE Laboratories Ground Floor");
        event2.setDescription("A 24-hour product prototype building challenge. Top teams win direct referrals to Zoho and Infosys.");
        eventRepository.save(event2);

        System.out.println("Sample college events seeded successfully!");
    }
}
