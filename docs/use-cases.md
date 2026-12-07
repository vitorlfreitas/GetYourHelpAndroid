# Use cases

What each kind of user can do in GetYourHelp

## Actors

| Actor          | Who                                                                                |
| -------------- | ---------------------------------------------------------------------------------- |
| Member         | Any signed-in user. Every member can post tasks and help with other people's tasks |
| Requester      | The member who posted a task                                                       |
| Helper         | A member who applies for task                                                      |

> Note: Requester and Helper are roles a member takes for one task.

## Use case diagrams

<!-- mermaid currently does not support Use Case diagrams -->

### Finding tasks

```mermaid
flowchart RL
    member["Member"]
    subgraph app["GetYourHelp"]
        step1(["Browse and filter tasks"])
        step2(["View a task"])
        step3(["Report a task"])
        step4(["Follow my tasks"])
    end
    step1 & step2 & step4 --- member
    step3 -.->|"«extend»"| step2
    classDef actor fill:#fff4dd,stroke:#b07d10,color:#222
    class member actor
```

### Working on a task

```mermaid
flowchart RL
    requester["Requester"]
    helper["Helper"]
    subgraph app["GetYourHelp"]
        step1(["Post a task"])
        step4(["Edit or Cancel a task"])
        step5(["Accept or decline an application"])
        step6(["Confirm completion"])
        step7(["Send a message | Start a Conversation"])
        step8(["Review"])
        step9(["Mark a payment as paid"])
        step10(["Apply for a task"])
        step12(["Mark the work as done"])
    end
    step1 & step4 & step5 & step6 & step7 & step8 & step9 --- requester
    helper --- step7 & step8 & step9 & step10 & step12
    classDef actor fill:#fff4dd,stroke:#b07d10,color:#222
    class requester,helper actor
```

## Not in this version

Some features were in the original proposal but are not implemented yet:

- **Push notifications.**
- **Contact support.**
- **Other people's profiles and ratings.** Profiles are private. A requester sees an applicant's name and message, but not their rating or reviews
- **Real payments.**
- **Deleting an account or a task.** A requester can cancel an open task, but nothing can be deleted from the app.
- **Changing a review, a message or a report** after it was sent
- **Moderating reports.** Reports are stored in Firestore for the team to read in the Firebase console. There are no admin screens, and a reported task stays visible until someone acts on it
- **Photos.** Tasks have no photos, and avatars show initials
- **A map inside the app.** "Open in Maps" hands over to a maps app instead
