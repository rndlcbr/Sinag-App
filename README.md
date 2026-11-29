<p align="center"> <img src="https://capsule-render.vercel.app/api?type=waving&color=gradient&customColorList=12,20,24&height=220&section=header&text=SINAG&fontSize=80&fontColor=ffffff&animation=fadeIn&fontAlignY=38&desc=El%20Ni%C3%B1o%20Awareness%20%26%20Preparedness%20System&descAlignY=60&descSize=20" alt="SINAG Banner" width="100%"> </p> <h3 align="center">☀️ A System for Information, News, Advisories, and Guides on El Niño Awareness and Preparedness with a Quiz Game</h3> <p align="center"> <img src="https://img.shields.io/badge/Java-17-f97316?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java 17"> <img src="https://img.shields.io/badge/OOP-Project-f59e0b?style=for-the-badge" alt="OOP"> <img src="https://img.shields.io/badge/VS_Code-Editor-0ea5e9?style=for-the-badge&logo=visualstudiocode&logoColor=white" alt="VS Code"> <img src="https://img.shields.io/badge/GitHub-Version_Control-24292e?style=for-the-badge&logo=github&logoColor=white" alt="GitHub"> </p> <p align="center"> <a href="#-about">About</a> • <a href="#-features">Features</a> • <a href="#-how-to-run">How to Run</a> • <a href="#-screenshots">Screenshots</a> • <a href="#-oop-concepts">OOP Concepts</a> • <a href="#-team">Team</a> </p>
📖 About

SINAG is a Java-based application designed as a centralized repository of reliable information about El Niño in the Philippines. It gives users access to educational articles, advisories, frequently asked questions (FAQs), and emergency preparedness guidelines.

It also includes administrative tools for content management and an interactive quiz module with automated scoring and feedback to check user understanding.

⚠️ The Problem

During El Niño, information about drought, heat, water shortage, and safety measures is often scattered across websites, social media posts, and announcements. Some of it is outdated, incomplete, or false. Many people do not know how to prepare or where to find trustworthy guidance.

SINAG addresses this by:

📚 Gathering El Niño information in one organized system
🏷️ Labeling each entry with its source and date posted so users can judge reliability
🔍 Making information easy to find through search and category filtering
🎮 Encouraging learning through a quiz
🎯 Objectives

General objective: To develop an information system that improves public awareness and preparedness for El Niño.

Specific objectives:

To provide educational articles, advisories, FAQs, and preparedness guides in one system
To allow an administrator to add, edit, and delete content
To let users search entries by keyword and filter them by category
To provide a quiz with scoring and feedback
👥 Target Users
User	What they can do
🧑‍🤝‍🧑 General Public	Browse educational articles, read advisories, view FAQs and preparedness guides, search or filter information, and take quizzes
🛠️ Administrator	Manage articles, advisories, FAQs, preparedness guides, announcements, quiz questions, answer choices, correct answers, and explanations
✨ Features
Feature	Description
📰 Educational Articles	Articles about El Niño causes, effects, and impacts
🚨 Public Advisories	View advisories with severity level and announcements
❓ FAQs	Quick answers to common questions
🗂️ Category Filtering	Show only one type of content at a time
🔐 Admin Panel	Password-protected add, edit, and delete of entries
🔎 Search	Search and filter information by topic
🎮 Interactive Quiz Game	Single-player quiz with score, correct/wrong feedback, the right answer, and a short explanation
🛠️ Technologies Used
Technology	Purpose
Show Image	Main programming language
Show Image	Version control
Show Image	ArrayList, Scanner, Random for data storage, input, and quiz randomization
🚀 How to Run
Clone the repository
bash
git clone https://github.com/<your-username>/Sinag-App.git
Open the folder in VS Code
Make sure JDK 17 or higher and the Extension Pack for Java are installed
Open the main class (e.g. Main.java) and click Run (or press F5)
📸 Screenshots
Main Menu	Articles
Main Menu	Articles
Advisories	Quiz Game
Advisories	Quiz
Admin Panel
Admin
🧠 OOP Concepts
Concept	How it's used in SINAG
🧱 Classes & Objects	Classes such as User, Administrator, Article, Advisory, QuizQuestion, and QuizGame
⚙️ Methods	displayContent(), searchContent(), publishAdvisory(), checkAnswer(), calculateScore(), manageQuestions()
🔒 Encapsulation	Private fields with public getters/setters to control access to user, content, and quiz data
🧬 Inheritance	A general Content class; Article, Advisory, FAQ, and PreparednessGuide inherit its common fields and behavior
🎭 Polymorphism	Method overriding so each content type has its own display behavior, handled through a common reference
🧩 Abstraction	Abstract classes or interfaces for shared content-management behavior
🛡️ Exception Handling	try-catch and validation for invalid input, missing fields, and unavailable records
📦 Data Handling	Arrays/collections for quiz choices, questions, and search results
🚧 Known Limitations
The system does not generate live weather forecasts or government warnings unless an official data integration is added
Advisory accuracy and timeliness depend on information entered and verified by authorized administrators
SINAG does not replace official announcements, weather bulletins, emergency services, or guidance from government agencies and local authorities
The quiz is for educational purposes only and does not certify a user's emergency-response capability
Advanced features and external integrations are outside the current scope
🔮 Future Improvements
[ ] Live data from PAGASA or other official sources
[ ] Push or SMS notifications for critical advisories
[ ] Multiplayer quiz and leaderboard
[ ] Database storage (MySQL or SQLite)
🤝 Team
Name	Role
Cabrera, Dwyane Lloyd D.	GUI and user-module lead: Java GUI, main menu, navigation, and public user functions
Ramirez, Fatima C.	Content and advisories organization, database storage, README and paper
Villanueva, Adrian Justine M.	Quiz and integration lead: quiz mechanics, scoring and feedback, module integration, and testing coordination
<p align="center"> Made with ☕ and Java for our OOP 101 project<br> <sub>For educational purposes only.</sub> </p> <p align="center"> <img src="https://capsule-render.vercel.app/api?type=waving&color=gradient&customColorList=12,20,24&height=100&section=footer" width="100%" alt="footer"> </p>