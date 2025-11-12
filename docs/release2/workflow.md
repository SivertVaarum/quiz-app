# Workflow

## Scrum Practices

- We used **GitHub issue boards** to manage our work, with each release acting as a **sprint** focused on completing a set of issues.  
- We had a **Scrum Master** who helped coordinate the team and guide discussions.  
- In our meetings, we discussed which tasks to prioritize and how to plan our work for the sprint.  
- We didn’t follow Scrum 100% strictly:  
  - We did not have daily stand-ups, because it was not practical for all team members to meet every day. Three days a week worked well enough.
  - We didn’t always review what had been done in the previous session, since the issues themselves clearly showed what each pair had worked on and was still working on.  
- Even with these adaptations, Scrum helped us stay organized, work iteratively, and keep everyone aware of progress.  

## Issues and User Stories

- All work started as **issues**, linked to the relevant user story.  
- Labels were used to categorize issues: **Custom, Bug Report, Documentation, Feature Request**.  
- Each issue was developed in its own branch, ensuring separation of work.  

## Branching and Pull Requests

- **Branch strategy:** One branch per issue, following a clear naming convention (issue number + title of issue)
- **Pull request rules:** At least 2 team members must review and approve before merging.  
- This ensured that code was reviewed, maintained quality, and prevented broken code from entering `main`.  

## Milestones

- We used one milestone for **Release 2**.  
- All issues related to that release were linked to the milestone.  
- This helped us track overall progress toward completing the release.  
- For a larger project with more features or sub-goals, it might make sense to use multiple milestones to group related issues, but for our project, a single milestone per release was sufficient.

## CI/CD and Automation

- Automated checks were integrated using **Maven**.  
- Each build automatically ran:
  - **JUnit 5**: unit tests for all modules  
  - **JaCoCo**: code coverage reports  
  - **Checkstyle**: code style validation  
  - **SpotBugs**: bug detection and unsafe code checks  
  - **SpotLess**: automatically formats and forces code style standards
- Pull requests could only be merged after these checks passed.  

## Commit and Code Review Culture

- We followed **Conventional Commits**, including scope, header, body, breaking changes, and issue references (`working on #issue` or `closes #issue`).  
- **Code review culture:** Feedback was mandatory for all PRs. This ensured everyone stayed familiar with the codebase and maintained high quality.