/*
    placement-posts.js
    Alumni Connect Portal
    Renders placement post cards into the placement-grid container from backend API.
    Falls back to high-quality dummy data if the API is not available.
*/

// API_BASE is resolved globally from common.js

/* --- Dummy Placement Data --- */
var placementData = [
    {
        company: "Infosys",
        role: "Systems Engineer",
        package: "3.6 LPA",
        deadline: "20 Jul 2024",
        description: "Entry-level role for engineering graduates. Training provided. Work on enterprise application development using Java and Spring Boot."
    },
    {
        company: "TCS",
        role: "Assistant System Engineer",
        package: "3.36 LPA",
        deadline: "25 Jul 2024",
        description: "Freshers are welcome. Roles involve software development, testing, and maintenance across multiple domains and technologies."
    },
    {
        company: "Wipro",
        role: "Project Engineer",
        package: "3.5 LPA",
        deadline: "28 Jul 2024",
        description: "Work on client projects in domains like banking and insurance. Exposure to Agile methodology and DevOps tools."
    },
    {
        company: "Zoho Corporation",
        role: "Software Developer",
        package: "5.0 LPA",
        deadline: "15 Jul 2024",
        description: "Product-based role. Candidates will build and maintain Zoho's SaaS products. Strong problem-solving and coding skills required."
    },
    {
        company: "Freshworks",
        role: "Associate Software Engineer",
        package: "8.0 LPA",
        deadline: "18 Jul 2024",
        description: "Work on Freshdesk and Freshsales product lines. Involves frontend and backend development. React and Ruby on Rails preferred."
    },
    {
        company: "Cognizant",
        role: "Programmer Analyst Trainee",
        package: "4.0 LPA",
        deadline: "30 Jul 2024",
        description: "Join CTS as a fresher and get trained in digital technologies. Work with clients across North America and Europe in IT services."
    },
    {
        company: "Amazon",
        role: "Cloud Support Associate",
        package: "6.5 LPA",
        deadline: "22 Jul 2024",
        description: "Support AWS customers with technical issues. Strong networking and Linux knowledge is a plus. Rotational shift work involved."
    },
    {
        company: "HCL Technologies",
        role: "Graduate Engineer Trainee",
        package: "3.8 LPA",
        deadline: "02 Aug 2024",
        description: "GET program for fresh graduates. Training in multiple technology stacks followed by project allocation based on performance."
    }
];

/* --- Render Cards --- */
function renderPlacementCards() {
    var grid = document.getElementById('placement-grid');
    if (!grid) return;

    fetch(API_BASE + '/placements')
        .then(function (res) {
            if (!res.ok) throw new Error("API error");
            return res.json();
        })
        .then(function (data) {
            if (!Array.isArray(data) || data.length === 0) {
                // Use dummy fallback if database is empty
                displayPosts(placementData);
            } else {
                // Map database fields to UI keys
                var formatted = data.map(function (post) {
                    return {
                        company: post.company || "N/A",
                        role: post.role || "N/A",
                        package: post.packageAmount || post.package || "N/A",
                        deadline: post.deadline || "N/A",
                        description: post.description || ""
                    };
                });
                displayPosts(formatted);
            }
        })
        .catch(function () {
            // Fallback to local dummy data if offline
            displayPosts(placementData);
        });
}

function displayPosts(posts) {
    var grid = document.getElementById('placement-grid');
    if (!grid) return;

    var html = '';
    posts.forEach(function (post) {
        html += '<div class="placement-card">';
        html +=   '<h3>' + post.company + '</h3>';
        html +=   '<p class="placement-meta"><i class="fas fa-user-tie"></i> Role: <span>' + post.role + '</span></p>';
        html +=   '<p class="placement-meta"><i class="fas fa-indian-rupee-sign"></i> Package: <span>' + post.package + '</span></p>';
        html +=   '<p class="placement-meta"><i class="fas fa-calendar-alt"></i> Deadline: <span>' + post.deadline + '</span></p>';
        html +=   '<p class="placement-desc">' + post.description + '</p>';
        html += '</div>';
    });

    grid.innerHTML = html;
}

// Run when page loads
document.addEventListener('DOMContentLoaded', function () {
    renderPlacementCards();
});
