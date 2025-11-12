# Quiz REST API

## Base Endpoint
`http://localhost:8080/quizzes`

All requests to the Quiz REST API are made relative to this base endpoint.

## Supported methods

* ### GET – Retrieve all quizzes

**Description:**  
Fetches a list of all quiz names currently stored on the server.

**URI:**  
`http://localhost:8080/quizzes`

**Method:**  
`GET`

**Parameters:**  
none

**Returns:**  
Content-Type: `application/json`

**Example Response:**
```json
["HistoryQuiz", "ScienceQuiz", "GeographyQuiz"] 
```

**Possible Status Codes**
- `200 OK` – Successfully retrieved list of quizzes  
- `500 Internal Server Error` – Server error retrieving quiz list 

<br>

**Example Request (curl)**
```bash
curl -X GET http://localhost:8080/quizzes
```

* ### GET - Retrieve a spesific quiz

**Description:**  
Fetches a quiz by its name

**URI:**  
`http://localhost:8080/quizzes/{quizName}`

**Method:**  
`GET`

**Parameters:**  
quiz-name: The name of the quiz to fetch (case-sensitive)

**Returns:**  
Content-type: application/json

**Example Respons**
```json
{
  "questions": [
    {
      "questionText": "What is the capital of France?",
      "correctOptionId": "a1b2c3d4-e5f6-7890-ab12-cd34ef567890",
      "options": [
        {"text": "Paris", "id": "a1b2c3d4-e5f6-7890-ab12-cd34ef567890"},
        {"text": "London", "id": "b2c3d4e5-f678-9012-ab34-cd56ef789012"},
        {"text": "Berlin", "id": "c3d4e5f6-7890-1234-ab56-cd78ef901234"}
      ]
    },
    {
      "questionText": "Which planet is known as the Red Planet?",
      "correctOptionId": "d4e5f678-9012-3456-ab78-cd90ef123456",
      "options": [
        {"text": "Mars", "id": "d4e5f678-9012-3456-ab78-cd90ef123456"},
        {"text": "Venus", "id": "e5f67890-1234-5678-ab90-cd12ef345678"},
        {"text": "Jupiter", "id": "f6789012-3456-7890-ab12-cd34ef567890"}
      ]
    }
  ], "name": "GeneralKnowledgeQuiz"
}
```

**Possible Status Codes**
- `200 OK` – Quiz retrieved successfully  
- `404 Not Found` – Quiz not found on server  
- `500 Internal Server Error` – Unexpected server error   

<br>

**Example Request**
```Bash
curl -X GET http://localhost:8080/quizzes/HistoryQuiz
```

* ### PUT – Create or update a quiz

**Description:**  
Creates a new quiz or updates an existing one with the given name.  
If a quiz with the same name already exists, it will be replaced.

**URI:**  
`http://localhost:8080/quizzes/{quizName}`

**Method:**  
`PUT`

**Parameters:**  
`quizName` – Name of the quiz to create or update

**Request Body:**  
Content-Type: `application/json; charset=UTF-8`

**Possible Status Codes**
- `204 No Content` – Quiz successfully created or updated  
- `400 Bad Request` – Invalid quiz data or failed to save  
- `500 Internal Server Error` – Unexpected server error  

<br>

**Example Request (curl)**
```bash
```bash
curl -X PUT http://localhost:8080/quizzes/ScienceAndHistoryQuiz \
  -H "Content-Type: application/json" \
  -d '{
        "questions": [
          {
            "questionText": "What is the chemical symbol for water?",
            "correctOptionId": "1111aaa1-bbbb-2222-cccc-3333dddd4444",
            "options": [
              {"text": "H2O", "id": "1111aaa1-bbbb-2222-cccc-3333dddd4444"},
              {"text": "O2", "id": "2222bbb2-cccc-3333-dddd-4444eeee5555"},
              {"text": "CO2", "id": "3333ccc3-dddd-4444-eeee-5555ffff6666"}
            ]
          },
          {
            "questionText": "Who was the first president of the United States?",
            "correctOptionId": "4444ddd4-eeee-5555-ffff-6666aaaa7777",
            "options": [
              {"text": "George Washington", "id": "4444ddd4-eeee-5555-ffff-6666aaaa7777"},
              {"text": "Thomas Jefferson", "id": "5555eee5-ffff-6666-aaaa-7777bbbb8888"},
              {"text": "Abraham Lincoln", "id": "6666fff6-aaaa-7777-bbbb-8888cccc9999"}
            ]
          }
        ], "name": "ScienceAndHistoryQuiz"
      }'
```

### DELETE – Remove a quiz

**Description:**  
Deletes a quiz from the server using its name.

**URI:**  
`http://localhost:8080/quizzes/{quizName}`

**Method:**  
`DELETE`

**Parameters:**  
`quizName` – The name of the quiz to delete

**Returns:**  
No content in the response body.

**Possible Status Codes**
- `204 No Content` – Quiz successfully deleted  
- `404 Not Found` – Quiz does not exist  
- `500 Internal Server Error` – Unexpected server error

<br>

**Example Request (curl)**
```bash
curl -X DELETE http://localhost:8080/quizzes/HistoryQuiz
```
