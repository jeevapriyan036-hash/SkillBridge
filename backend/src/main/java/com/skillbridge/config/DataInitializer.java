package com.skillbridge.config;

import com.skillbridge.entity.*;
import com.skillbridge.repository.*;
import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Seeds the predefined skill catalog, 6 career roles with required skill levels,
 * and curated learning roadmap steps idempotently before the web server accepts traffic.
 */
@Component
public class DataInitializer implements SmartInitializingSingleton {

    private final SkillRepository skillRepository;
    private final CareerRoleRepository careerRoleRepository;
    private final LearningStepRepository learningStepRepository;
    private final TransactionTemplate transactionTemplate;

    public DataInitializer(SkillRepository skillRepository,
                           CareerRoleRepository careerRoleRepository,
                           LearningStepRepository learningStepRepository,
                           TransactionTemplate transactionTemplate) {
        this.skillRepository = skillRepository;
        this.careerRoleRepository = careerRoleRepository;
        this.learningStepRepository = learningStepRepository;
        this.transactionTemplate = transactionTemplate;
    }

    @Override
    public void afterSingletonsInstantiated() {
        transactionTemplate.executeWithoutResult(status -> {
            Map<String, Skill> skills = seedSkills();
            seedCareerRoles(skills);
            seedLearningSteps(skills);
        });
    }

    private Map<String, Skill> seedSkills() {
        Map<String, Skill> skillMap = new HashMap<>();
        List<SkillSeed> seeds = List.of(
                new SkillSeed("Java", "Programming Languages", "Core Java syntax, collections, streams, generics, and exception handling."),
                new SkillSeed("Python", "Programming Languages", "Python syntax, data structures, virtual environments, and standard libraries."),
                new SkillSeed("JavaScript", "Frontend & Web", "Modern ES6+ JavaScript, async/await, DOM manipulation, and browser APIs."),
                new SkillSeed("HTML", "Frontend & Web", "Semantic HTML5 markup, forms, accessibility landmarks, and document structure."),
                new SkillSeed("CSS", "Frontend & Web", "Modern CSS3, Flexbox, CSS Grid, custom properties, and animations."),
                new SkillSeed("React", "Frontend & Web", "Component architecture, hooks, state management, routing, and API integration."),
                new SkillSeed("Responsive Design", "Frontend & Web", "Mobile-first layouts, fluid grids, media queries, and cross-device usability."),
                new SkillSeed("OOP", "CS Fundamentals", "Object-oriented design, encapsulation, inheritance, polymorphism, and SOLID basics."),
                new SkillSeed("Spring Boot", "Backend & APIs", "Spring Boot, dependency injection, Spring Data JPA, validation, and Spring Security."),
                new SkillSeed("Flask or Django", "Backend & APIs", "Python web frameworks, routing, ORM models, templates, and middleware."),
                new SkillSeed("REST APIs", "Backend & APIs", "HTTP methods, status codes, JSON contracts, pagination, and API authentication."),
                new SkillSeed("SQL", "Databases", "Relational schema design, joins, aggregations, indexing, and query optimization."),
                new SkillSeed("Git", "Developer Tools", "Version control branching, pull requests, resolving merge conflicts, and GitHub workflows."),
                new SkillSeed("Excel", "Data & Analytics", "Formulas, pivot tables, lookup functions, data cleaning, and reporting dashboards."),
                new SkillSeed("Statistics", "Data & AI", "Probability distributions, hypothesis testing, correlation, and statistical inference."),
                new SkillSeed("Data Visualization", "Data & Analytics", "Designing clear charts, storytelling with metrics, and BI or Python plotting tools."),
                new SkillSeed("Mathematics", "Data & AI", "Linear algebra, vectors, matrices, derivatives, and optimization fundamentals."),
                new SkillSeed("Machine Learning", "Data & AI", "Supervised/unsupervised algorithms, feature engineering, cross-validation, and scikit-learn."),
                new SkillSeed("Deep Learning", "Data & AI", "Neural networks, backpropagation, CNNs/RNNs, and PyTorch or TensorFlow workflows."),
                new SkillSeed("Data Structures & Algorithms", "CS Fundamentals", "Arrays, trees, graphs, hashing, sorting, and time/space complexity analysis."),
                new SkillSeed("Docker", "Developer Tools", "Containerizing applications with Dockerfiles and running local multi-container stacks.")
        );

        for (SkillSeed seed : seeds) {
            Skill skill = skillRepository.findByNameIgnoreCase(seed.name())
                    .orElseGet(() -> skillRepository.save(new Skill(seed.name(), seed.category(), seed.description())));
            skillMap.put(seed.name(), skill);
        }
        return skillMap;
    }

    private void seedCareerRoles(Map<String, Skill> skills) {
        if (careerRoleRepository.count() > 0) {
            return;
        }

        createRole(
                "Java Developer",
                "java-developer",
                "Build reliable backend applications, enterprise APIs, and database-driven services with Java and Spring Boot.",
                "Java Developers design clean object-oriented backend systems, persist relational data with SQL/JPA, and expose secure REST APIs.",
                "High Campus Demand",
                skills,
                List.of(
                        new ReqSeed("Java", SkillLevel.ADVANCED, 1, "Primary programming language for backend business logic."),
                        new ReqSeed("OOP", SkillLevel.ADVANCED, 2, "Essential for maintainable service and domain modeling."),
                        new ReqSeed("SQL", SkillLevel.INTERMEDIATE, 3, "Required for relational schema design and JPA query tuning."),
                        new ReqSeed("Spring Boot", SkillLevel.INTERMEDIATE, 4, "Industry-standard framework for Java web services."),
                        new ReqSeed("REST APIs", SkillLevel.INTERMEDIATE, 5, "Core communication layer for web and mobile clients."),
                        new ReqSeed("Git", SkillLevel.INTERMEDIATE, 6, "Daily collaboration and version control workflow.")
                )
        );

        createRole(
                "Python Developer",
                "python-developer",
                "Develop web backends, automation services, and API platforms using Python, Flask or Django, and SQL.",
                "Python Developers write readable server-side applications, design clean APIs with Flask or Django, and manage relational data.",
                "Versatile Role",
                skills,
                List.of(
                        new ReqSeed("Python", SkillLevel.ADVANCED, 1, "Core language proficiency including idiomatic patterns and packaging."),
                        new ReqSeed("OOP", SkillLevel.INTERMEDIATE, 2, "Needed for structured modules, models, and services."),
                        new ReqSeed("SQL", SkillLevel.INTERMEDIATE, 3, "Database querying and schema integration."),
                        new ReqSeed("Flask or Django", SkillLevel.INTERMEDIATE, 4, "Primary Python backend web framework expertise."),
                        new ReqSeed("REST APIs", SkillLevel.INTERMEDIATE, 5, "Designing and securing JSON endpoints."),
                        new ReqSeed("Git", SkillLevel.INTERMEDIATE, 6, "Collaborative branching and release management.")
                )
        );

        createRole(
                "Frontend Developer",
                "frontend-developer",
                "Craft accessible, responsive, interactive user interfaces using modern HTML, CSS, JavaScript, and React.",
                "Frontend Developers translate product designs into fast, responsive web applications with component-based UI engineering.",
                "Product Focused",
                skills,
                List.of(
                        new ReqSeed("HTML", SkillLevel.ADVANCED, 1, "Semantic structure and accessible web foundations."),
                        new ReqSeed("CSS", SkillLevel.ADVANCED, 2, "Layout systems, visual polish, and design consistency."),
                        new ReqSeed("JavaScript", SkillLevel.ADVANCED, 3, "Interactive client logic, state, and asynchronous fetches."),
                        new ReqSeed("React", SkillLevel.INTERMEDIATE, 4, "Component-driven UI engineering and hooks."),
                        new ReqSeed("Responsive Design", SkillLevel.INTERMEDIATE, 5, "Ensuring seamless usability across desktop and mobile."),
                        new ReqSeed("Git", SkillLevel.INTERMEDIATE, 6, "Collaborating cleanly on frontend codebases.")
                )
        );

        createRole(
                "Full Stack Developer",
                "full-stack-developer",
                "Deliver end-to-end web products combining React user interfaces with Java Spring Boot backends and SQL databases.",
                "Full Stack Developers bridge client and server layers, building complete features from UI components to database tables.",
                "Most Versatile",
                skills,
                List.of(
                        new ReqSeed("HTML", SkillLevel.INTERMEDIATE, 1, "Structured UI markup for web views."),
                        new ReqSeed("CSS", SkillLevel.INTERMEDIATE, 2, "Styling components and responsive layouts."),
                        new ReqSeed("JavaScript", SkillLevel.INTERMEDIATE, 3, "Frontend logic and API consumption."),
                        new ReqSeed("React", SkillLevel.INTERMEDIATE, 4, "Building interactive single-page frontends."),
                        new ReqSeed("Java", SkillLevel.INTERMEDIATE, 5, "Writing reliable backend services."),
                        new ReqSeed("Spring Boot", SkillLevel.INTERMEDIATE, 6, "Structuring REST controllers, security, and JPA layers."),
                        new ReqSeed("SQL", SkillLevel.INTERMEDIATE, 7, "Persisting and querying application data."),
                        new ReqSeed("Git", SkillLevel.INTERMEDIATE, 8, "Managing full-stack commits and branches.")
                )
        );

        createRole(
                "Data Analyst",
                "data-analyst",
                "Turn raw datasets into actionable business insights using SQL, Excel, Python, Statistics, and Data Visualization.",
                "Data Analysts query databases, validate statistical trends, and communicate metrics clearly through dashboards and reports.",
                "Analytics Track",
                skills,
                List.of(
                        new ReqSeed("Excel", SkillLevel.INTERMEDIATE, 1, "Fast ad-hoc analysis, pivot tables, and stakeholder reporting."),
                        new ReqSeed("SQL", SkillLevel.ADVANCED, 2, "Extracting, joining, and aggregating large relational tables."),
                        new ReqSeed("Python", SkillLevel.INTERMEDIATE, 3, "Automating data cleaning and exploratory notebooks."),
                        new ReqSeed("Statistics", SkillLevel.INTERMEDIATE, 4, "Avoiding false conclusions with sound statistical reasoning."),
                        new ReqSeed("Data Visualization", SkillLevel.INTERMEDIATE, 5, "Communicating insights through clear visual stories.")
                )
        );

        createRole(
                "AI/ML Engineer",
                "ai-ml-engineer",
                "Train, evaluate, and deploy machine learning and deep learning models grounded in math, statistics, and Python.",
                "AI/ML Engineers combine mathematical rigor with software engineering to turn experimental models into reliable pipelines.",
                "Fastest Growing",
                skills,
                List.of(
                        new ReqSeed("Python", SkillLevel.ADVANCED, 1, "Primary ecosystem for data prep, modeling, and tooling."),
                        new ReqSeed("Mathematics", SkillLevel.INTERMEDIATE, 2, "Linear algebra and calculus behind model optimization."),
                        new ReqSeed("Statistics", SkillLevel.INTERMEDIATE, 3, "Probability, distributions, and rigorous model evaluation."),
                        new ReqSeed("Machine Learning", SkillLevel.INTERMEDIATE, 4, "Classical ML algorithms, validation, and tuning."),
                        new ReqSeed("Deep Learning", SkillLevel.INTERMEDIATE, 5, "Neural architectures and modern deep learning frameworks."),
                        new ReqSeed("SQL", SkillLevel.INTERMEDIATE, 6, "Pulling training and feature datasets from databases."),
                        new ReqSeed("Git", SkillLevel.INTERMEDIATE, 7, "Versioning experiments, code, and notebooks.")
                )
        );
    }

    private void createRole(String name, String slug, String shortDesc, String overview, String demandTag,
                            Map<String, Skill> skills, List<ReqSeed> reqs) {
        CareerRole role = new CareerRole(name, slug, shortDesc, overview, demandTag);
        for (ReqSeed req : reqs) {
            Skill skill = skills.get(req.skillName());
            if (skill != null) {
                role.getRequiredSkills().add(new RoleSkillRequirement(role, skill, req.level(), req.order(), req.rationale()));
            }
        }
        careerRoleRepository.save(role);
    }

    private void seedLearningSteps(Map<String, Skill> skills) {
        if (learningStepRepository.count() > 0) {
            return;
        }

        addSteps(skills, "Java", List.of(
                new StepSeed(SkillLevel.BEGINNER, 1, "Java Core Syntax & Control Flow", "COURSE", "Oracle Dev.java", "https://dev.java/learn/", 10, "Master variables, loops, methods, arrays, and JVM basics."),
                new StepSeed(SkillLevel.INTERMEDIATE, 2, "Collections, Generics & Streams", "DOCS", "Baeldung / Dev.java", "https://dev.java/learn/api/collections-framework/", 12, "Practice List, Map, Set, Optional, and functional Stream pipelines."),
                new StepSeed(SkillLevel.ADVANCED, 3, "Concurrency & JVM Performance CLI Project", "PROJECT", "SkillBridge Practice", "https://dev.java/learn/jvm/", 14, "Build a multi-threaded task processor with clean exception handling and unit tests.")
        ));

        addSteps(skills, "Python", List.of(
                new StepSeed(SkillLevel.BEGINNER, 1, "Python Fundamentals & Data Structures", "DOCS", "Python.org Tutorial", "https://docs.python.org/3/tutorial/", 8, "Learn lists, dicts, comprehensions, functions, and virtual environments."),
                new StepSeed(SkillLevel.INTERMEDIATE, 2, "Modules, File I/O & Testing with pytest", "PRACTICE", "Real Python", "https://realpython.com/", 10, "Structure packages cleanly and write automated pytest suites."),
                new StepSeed(SkillLevel.ADVANCED, 3, "Async Python, Decorators & CLI Automation", "PROJECT", "Python Docs", "https://docs.python.org/3/library/asyncio.html", 12, "Build an asynchronous API client and data pipeline with type hints.")
        ));

        addSteps(skills, "JavaScript", List.of(
                new StepSeed(SkillLevel.BEGINNER, 1, "Modern JavaScript (ES6+) & DOM Basics", "DOCS", "MDN Web Docs", "https://developer.mozilla.org/en-US/docs/Web/JavaScript/Guide", 10, "Understand let/const, arrow functions, array methods, and DOM events."),
                new StepSeed(SkillLevel.INTERMEDIATE, 2, "Closures, Promises & Fetch Async Patterns", "PRACTICE", "JavaScript.info", "https://javascript.info/async", 10, "Master event loop behavior, async/await, and error handling with Fetch."),
                new StepSeed(SkillLevel.ADVANCED, 3, "Interactive Browser State & Modular Architecture", "PROJECT", "MDN Web Docs", "https://developer.mozilla.org/en-US/docs/Web/JavaScript/Guide/Modules", 12, "Build a modular web app with client-side caching and clean state separation.")
        ));

        addSteps(skills, "HTML", List.of(
                new StepSeed(SkillLevel.BEGINNER, 1, "Semantic HTML5 Elements & Document Structure", "DOCS", "MDN Web Docs", "https://developer.mozilla.org/en-US/docs/Learn/HTML", 5, "Use header, nav, main, section, and accessible headings properly."),
                new StepSeed(SkillLevel.INTERMEDIATE, 2, "Forms, Validation & Tables", "PRACTICE", "web.dev", "https://web.dev/learn/html", 6, "Build accessible forms with native validation attributes and labels."),
                new StepSeed(SkillLevel.ADVANCED, 3, "ARIA Landmarks & Accessibility Audits", "PROJECT", "web.dev Accessibility", "https://web.dev/learn/accessibility", 6, "Audit keyboard navigation, focus states, and screen-reader semantics.")
        ));

        addSteps(skills, "CSS", List.of(
                new StepSeed(SkillLevel.BEGINNER, 1, "Box Model, Selectors & Typography", "DOCS", "MDN CSS Basics", "https://developer.mozilla.org/en-US/docs/Learn/CSS", 6, "Control spacing, cascade specificity, and clean typographic hierarchy."),
                new StepSeed(SkillLevel.INTERMEDIATE, 2, "Flexbox & CSS Grid Layouts", "PRACTICE", "web.dev Learn CSS", "https://web.dev/learn/css", 10, "Build multi-column dashboards and card grids without layout hacks."),
                new StepSeed(SkillLevel.ADVANCED, 3, "Design Tokens, Transitions & Architecture", "PROJECT", "CSS-Tricks", "https://css-tricks.com/guides/", 10, "Create a reusable CSS3 token system with dark/light theming and polished states.")
        ));

        addSteps(skills, "React", List.of(
                new StepSeed(SkillLevel.BEGINNER, 1, "Components, Props & JSX Thinking", "DOCS", "React.dev", "https://react.dev/learn", 8, "Build reusable functional components and render dynamic lists cleanly."),
                new StepSeed(SkillLevel.INTERMEDIATE, 2, "Hooks, React Router & API Integration", "PROJECT", "React.dev Reference", "https://react.dev/reference/react", 14, "Manage form state, useEffect lifecycle, protected routes, and Axios calls."),
                new StepSeed(SkillLevel.ADVANCED, 3, "Performance & Custom Hooks Architecture", "PROJECT", "React.dev", "https://react.dev/learn/reusing-logic-with-custom-hooks", 12, "Extract reusable hooks and optimize rendering across complex views.")
        ));

        addSteps(skills, "Responsive Design", List.of(
                new StepSeed(SkillLevel.BEGINNER, 1, "Viewport Meta & Mobile-First Media Queries", "DOCS", "web.dev", "https://web.dev/learn/design", 5, "Design layouts that scale naturally from 360px phones to 1440px monitors."),
                new StepSeed(SkillLevel.INTERMEDIATE, 2, "Fluid Typography, Clamp & Responsive Nav", "PROJECT", "MDN Responsive", "https://developer.mozilla.org/en-US/docs/Learn/CSS/CSS_layout/Responsive_Design", 8, "Implement responsive tables, collapsible navigation, and fluid spacing.")
        ));

        addSteps(skills, "OOP", List.of(
                new StepSeed(SkillLevel.BEGINNER, 1, "Classes, Objects & Encapsulation", "COURSE", "Refactoring Guru", "https://refactoring.guru/design-patterns", 6, "Model real-world entities with clear responsibilities and access control."),
                new StepSeed(SkillLevel.INTERMEDIATE, 2, "Inheritance, Interfaces & Polymorphism", "PRACTICE", "Dev.java OOP", "https://dev.java/learn/oop/", 8, "Favor composition over inheritance and design clean interfaces."),
                new StepSeed(SkillLevel.ADVANCED, 3, "SOLID Principles & Practical Design Patterns", "PROJECT", "Refactoring Guru", "https://refactoring.guru/design-patterns/catalog", 10, "Refactor a tightly coupled module using Strategy and Factory patterns.")
        ));

        addSteps(skills, "Spring Boot", List.of(
                new StepSeed(SkillLevel.BEGINNER, 1, "Spring Boot Starters, DI & REST Controllers", "DOCS", "Spring.io Guides", "https://spring.io/guides", 10, "Build your first Spring Boot app with layered Controller-Service-Repository."),
                new StepSeed(SkillLevel.INTERMEDIATE, 2, "Spring Data JPA, Validation & Spring Security JWT", "PROJECT", "Spring Security Docs", "https://docs.spring.io/spring-security/reference/", 16, "Persist entities in MySQL, handle DTO validation, and secure endpoints with JWT."),
                new StepSeed(SkillLevel.ADVANCED, 3, "Integration Testing & Exception Handling", "PROJECT", "Spring Testing Guide", "https://spring.io/guides/gs/testing-web", 10, "Write MockMvc integration tests and centralized @RestControllerAdvice handlers.")
        ));

        addSteps(skills, "Flask or Django", List.of(
                new StepSeed(SkillLevel.BEGINNER, 1, "Routes, Views & Request Handling", "DOCS", "Flask / Django Docs", "https://docs.djangoproject.com/en/stable/intro/tutorial01/", 8, "Create routes, templates, and JSON responses in Flask or Django."),
                new StepSeed(SkillLevel.INTERMEDIATE, 2, "ORM Models, Auth & REST Endpoints", "PROJECT", "Django REST / Flask", "https://flask.palletsprojects.com/", 14, "Build a database-backed REST API with authentication and migrations.")
        ));

        addSteps(skills, "REST APIs", List.of(
                new StepSeed(SkillLevel.BEGINNER, 1, "HTTP Verbs, Status Codes & JSON Contracts", "DOCS", "MDN HTTP", "https://developer.mozilla.org/en-US/docs/Web/HTTP/Methods", 6, "Design predictable resource URLs and return proper 2xx/4xx/5xx codes."),
                new StepSeed(SkillLevel.INTERMEDIATE, 2, "Pagination, Filtering & Bearer Token Auth", "PROJECT", "RESTfulAPI.net", "https://restfulapi.net/", 8, "Implement secured CRUD endpoints and test every contract with Postman/curl.")
        ));

        addSteps(skills, "SQL", List.of(
                new StepSeed(SkillLevel.BEGINNER, 1, "SELECT, WHERE, ORDER BY & Normalization", "PRACTICE", "SQLBolt", "https://sqlbolt.com/", 6, "Write clean queries and design normalized tables with primary/foreign keys."),
                new StepSeed(SkillLevel.INTERMEDIATE, 2, "JOINs, GROUP BY, Subqueries & Constraints", "PRACTICE", "PostgreSQL/MySQL Tutorial", "https://dev.mysql.com/doc/refman/8.0/en/tutorial.html", 10, "Solve multi-table reporting queries and enforce unique/foreign key integrity."),
                new StepSeed(SkillLevel.ADVANCED, 3, "Window Functions, Indexes & Query Plans", "PROJECT", "Use The Index, Luke", "https://use-the-index-luke.com/", 10, "Optimize slow queries using EXPLAIN and composite indexes.")
        ));

        addSteps(skills, "Git", List.of(
                new StepSeed(SkillLevel.BEGINNER, 1, "Init, Stage, Commit & Push Basics", "DOCS", "Git Handbook", "https://git-scm.com/book/en/v2", 4, "Track project history cleanly with meaningful commit messages and .gitignore."),
                new StepSeed(SkillLevel.INTERMEDIATE, 2, "Branching, Pull Requests & Merge Conflicts", "PRACTICE", "Learn Git Branching", "https://learngitbranching.js.org/", 6, "Collaborate on feature branches, review PRs, and resolve conflicts safely.")
        ));

        addSteps(skills, "Excel", List.of(
                new StepSeed(SkillLevel.BEGINNER, 1, "Formulas, Formatting & Data Cleaning", "COURSE", "Microsoft Excel Support", "https://support.microsoft.com/en-us/excel", 6, "Use IF, SUMIFS, COUNTIFS, TRIM, and conditional formatting effectively."),
                new StepSeed(SkillLevel.INTERMEDIATE, 2, "XLOOKUP, Pivot Tables & KPI Dashboards", "PROJECT", "ExcelJet", "https://exceljet.net/", 10, "Build a multi-tab sales or academic performance dashboard with Pivot Charts.")
        ));

        addSteps(skills, "Statistics", List.of(
                new StepSeed(SkillLevel.BEGINNER, 1, "Descriptive Stats & Probability Basics", "COURSE", "Khan Academy", "https://www.khanacademy.org/math/statistics-probability", 8, "Understand mean/median/variance, conditional probability, and distributions."),
                new StepSeed(SkillLevel.INTERMEDIATE, 2, "Hypothesis Testing, p-Values & Regression", "PRACTICE", "StatQuest", "https://statquest.org/", 12, "Run t-tests, chi-square tests, confidence intervals, and linear regression.")
        ));

        addSteps(skills, "Data Visualization", List.of(
                new StepSeed(SkillLevel.BEGINNER, 1, "Choosing the Right Chart & Visual Clarity", "DOCS", "Storytelling with Data", "https://www.storytellingwithdata.com/", 6, "Avoid cluttered charts; pick bar, line, scatter, or radar charts intentionally."),
                new StepSeed(SkillLevel.INTERMEDIATE, 2, "Interactive Dashboards (Matplotlib / BI / Recharts)", "PROJECT", "Matplotlib Docs", "https://matplotlib.org/stable/tutorials/index.html", 10, "Create an executive dashboard communicating 3+ key metrics clearly.")
        ));

        addSteps(skills, "Mathematics", List.of(
                new StepSeed(SkillLevel.BEGINNER, 1, "Vectors, Matrices & Dot Products", "COURSE", "3Blue1Brown", "https://www.3blue1brown.com/topics/linear-algebra", 8, "Build geometric intuition for linear transformations and matrix multiplication."),
                new StepSeed(SkillLevel.INTERMEDIATE, 2, "Gradients, Partial Derivatives & Optimization", "COURSE", "Khan Academy Calculus", "https://www.khanacademy.org/math/multivariable-calculus", 10, "Connect chain rule and gradient descent to ML training loops.")
        ));

        addSteps(skills, "Machine Learning", List.of(
                new StepSeed(SkillLevel.BEGINNER, 1, "Train/Test Split, Regression & Classification", "COURSE", "Google ML Crash Course", "https://developers.google.com/machine-learning/crash-course", 10, "Understand overfitting, bias-variance tradeoff, and core loss functions."),
                new StepSeed(SkillLevel.INTERMEDIATE, 2, "Scikit-Learn Pipelines & Model Evaluation", "PROJECT", "scikit-learn User Guide", "https://scikit-learn.org/stable/user_guide.html", 14, "Build an end-to-end tabular prediction pipeline with cross-validation and F1/ROC metrics.")
        ));

        addSteps(skills, "Deep Learning", List.of(
                new StepSeed(SkillLevel.BEGINNER, 1, "Perceptrons, Activations & Backpropagation", "COURSE", "fast.ai / PyTorch", "https://pytorch.org/tutorials/", 10, "Implement a basic neural network and trace forward/backward passes."),
                new StepSeed(SkillLevel.INTERMEDIATE, 2, "CNNs, Transfer Learning & Training Diagnostics", "PROJECT", "PyTorch Tutorials", "https://pytorch.org/tutorials/beginner/blitz/cifar10_tutorial.html", 14, "Fine-tune an image or text model and monitor training vs validation curves.")
        ));

        addSteps(skills, "Data Structures & Algorithms", List.of(
                new StepSeed(SkillLevel.BEGINNER, 1, "Arrays, HashMaps, Stacks & Queues", "PRACTICE", "NeetCode / Visualgo", "https://visualgo.net/en", 10, "Master Big-O notation and fundamental linear data structures."),
                new StepSeed(SkillLevel.INTERMEDIATE, 2, "Trees, Graphs, Recursion & Dynamic Programming", "PRACTICE", "CS50 / LeetCode", "https://visualgo.net/en/dfsbfs", 16, "Solve BFS/DFS, binary search, and classic dynamic programming problems.")
        ));

        addSteps(skills, "Docker", List.of(
                new StepSeed(SkillLevel.BEGINNER, 1, "Containers, Images & Writing a Dockerfile", "DOCS", "Docker Get Started", "https://docs.docker.com/get-started/", 6, "Package a backend or frontend service into a reproducible container image."),
                new StepSeed(SkillLevel.INTERMEDIATE, 2, "Docker Compose for App + MySQL Stacks", "PROJECT", "Docker Compose Docs", "https://docs.docker.com/compose/", 6, "Orchestrate your web app and MySQL database locally with a single command.")
        ));
    }

    private void addSteps(Map<String, Skill> skills, String skillName, List<StepSeed> steps) {
        Skill skill = skills.get(skillName);
        if (skill == null) {
            return;
        }
        for (StepSeed s : steps) {
            learningStepRepository.save(new LearningStep(
                    skill, s.targetLevel(), s.stepOrder(), s.title(),
                    s.resourceType(), s.provider(), s.resourceUrl(),
                    s.estimatedHours(), s.description()
            ));
        }
    }

    private record SkillSeed(String name, String category, String description) {}
    private record ReqSeed(String skillName, SkillLevel level, int order, String rationale) {}
    private record StepSeed(SkillLevel targetLevel, int stepOrder, String title, String resourceType,
                            String provider, String resourceUrl, int estimatedHours, String description) {}
}
