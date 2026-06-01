# CV Evaluator

A backend-only Spring Boot API that accepts an image of a CV, sends it to Gemini with the required CV evaluation prompt, parses the AI JSON response, and returns a structured score.

## Tech Stack

- Java 17
- Spring Boot 3
- Gemini Generative Language API
- Maven

## Setup

Create a Gemini API key, then set it as an environment variable:

```powershell
$env:GEMINI_API_KEY="your-gemini-api-key"
```

Optional model override:

```powershell
$env:GEMINI_MODEL="gemini-1.5-flash"
```

Run the project:

```bash
mvn spring-boot:run
```

The API runs on:

```text
http://localhost:8080
```

## API Endpoint

```http
POST /api/cv/evaluate
Content-Type: multipart/form-data
```

### Request

Use a CV image file as the `image` form field. The API accepts JPG, PNG, and WEBP files.

Example using my CV image file:

```bash
curl -X POST "http://localhost:8080/api/cv/evaluate" \
  -F "image=@./samples/my-cv.png"
```

### Response

Example response from my CV image:

```json
{
  "formatting_score": 8,
  "content_score": 7,
  "skills_score": 8,
  "experience_score": 6,
  "professionalism_score": 8,
  "total_score": 37,
  "percentage": 74,
  "strengths": [
    "The CV has clear sections for education, skills, projects, and contact information.",
    "Technical skills are relevant for software development roles.",
    "Project descriptions show practical experience with modern web technologies."
  ],
  "weaknesses": [
    "Some project impact is described without measurable results.",
    "Experience section could be stronger with internship or professional work details.",
    "A few bullet points are broad and could use more action-oriented language."
  ],
  "suggestions": [
    "Add quantified achievements such as performance improvements, user counts, or project outcomes.",
    "Rewrite bullets using strong action verbs and specific responsibilities.",
    "Include more details about real-world experience, teamwork, deployment, or client-facing work."
  ]
}
```

### Error Response

```json
{
  "message": "Only JPG, PNG, or WEBP CV images are allowed."
}
```

## AI Prompt

The project uses the assignment prompt from:

```text
https://pastebin.com/Mu4bU778
```

The prompt asks the AI to return only JSON with:

- formatting_score
- content_score
- skills_score
- experience_score
- professionalism_score
- total_score
- percentage
- strengths
- weaknesses
- suggestions

## Project Structure

```text
src/main/java/com/example/cvevaluator
|-- config
|-- controller
|-- dto
|-- exception
`-- service
```

## Notes

- No UI is included because this is a backend-only assignment.
- The uploaded image is not stored on disk.
- `GEMINI_API_KEY` is required before calling the evaluation endpoint.
