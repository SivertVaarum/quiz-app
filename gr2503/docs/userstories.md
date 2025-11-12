# User Stories

This document collects user stories intended to uncover requirements that the system must fulfill.   

---

## Start Quiz (us-1) (part of relase 1)

**As a quiz player I want to start a quiz from the main menu, so that I can begin answering questions.**

### User needs
- The user needs a way to begin playing a quiz.

### Important to be able to see
- A list of available quizzes.  
- The title of the selected quiz.  

### Important to be able to do
- Select and load a quiz from files.

## Answer Question (us-2) (part of relase 1)

**As a quiz player I want to select an answer option for each question.**

### User needs
- The user needs to interact with the question by choosing one of the given options.  
- The system must register the chosen answer and give a response.  

### Important to be able to see
- The current question text.  
- All available answer alternatives.  
- If the answer was correct. 

### Important to be able to do
- Click/tap on an answer option.  
- Proceed to the next question.  

## Create Quiz (us-3)

**As a quiz creator I want to be able to create a new quiz in the app, so that I can design my own quiz competitions.**

### User needs
- The user needs to create a quiz with a title/name.  
- The quiz must contain questions with answer alternatives.  
- The user must be able to define which answer is correct.  
- The user wants to easily add multiple questions over time.  

### Important to be able to see
- An overview of the questions already added to the quiz.  
- Which question is currently being edited.  
- The answer alternatives linked to each question.  

### Important to be able to do
- Create a new quiz (with title).  
- Add new questions.  
- Add answer alternatives to each question.  
- Mark the correct answer.  
- Edit or delete questions and answer alternatives.  

## Time-based Scoring (us-4)

**As a quiz player I want the score to depend on how fast I answer, so that I am rewarded for quick and correct responses.**

### User needs
- The user needs a scoring system that rewards both correctness and speed.  
- The system must calculate points consistently for all players.  

### Important to be able to see
- The points awarded for a correct answer.  
- How the score is affected by response time.  

### Important to be able to do
- Receive points immediately after answering a question.  
- Gain more points for faster correct answers.  
- Still receive fewer points if correct but slower.  
- Get 0 points if the answer is incorrect, regardless of speed.  

## Review Results (us-5)

**As a quiz player I want to review my results after completing a quiz, so that I can see what I got right and wrong and learn from my mistakes.**

### User needs
- The user needs to see a summary of their performance after finishing the quiz.  
- The user wants to know which answers were correct and which were wrong.  
- The user wants to understand their total score.  

### Important to be able to see
- A list of all questions with chosen answers.  
- The correct answers for each question.  
- The total score achieved in the quiz.  

### Important to be able to do
- View a results page immediately after completing the quiz.  
- Restart the quiz or return to the main menu. 

