# GetYourHelp Workflow

```mermaid
sequenceDiagram
    autonumber
    actor R as Requester
    participant A as App (requester's phone)
    participant F as Firebase (Auth + Firestore)
    participant B as App (helper's phone)
    actor H as Helper

    Note over R,H: Sign in
    R->>A: Sign in with email or Google
    A->>F: Firebase Authentication
    F-->>A: Session and profile
    H->>B: Sign in with email or Google
    B->>F: Firebase Authentication
    F-->>B: Session and profile

    Note over R,H: Post a task
    R->>A: Post a task and tap Use my current location
    A->>A: Read the GPS and look up the area name
    A->>F: Save the task as OPEN with an approximate position
    Note over F: Security rules check every write
    F-->>B: Live update
    B->>B: Calculate the distance from the helper
    B-->>H: Task appears in Browse with its distance

    Note over R,H: Apply
    H->>B: Apply with a payment method and a message
    B->>F: Save the application as PENDING (one per helper)
    F-->>A: Live update
    A-->>R: Application appears on the task page

    opt While the task is still open
        R->>A: Edit or cancel the task
        A->>F: Save the changes or set the task to CANCELLED
        H->>B: Withdraw the application and apply again
        B->>F: Set the application to WITHDRAWN, then PENDING
    end

    Note over R,H: Accept a helper
    alt Requester accepts
        R->>A: Accept the application
        A->>F: Transaction - application ACCEPTED, others DECLINED, task ASSIGNED, payment record for paid tasks
        F-->>B: Live update
        B-->>H: Task is Ongoing
    else Requester declines
        R->>A: Decline the application
        A->>F: Set the application to DECLINED
        F-->>B: Live update
        B-->>H: Application declined
    end

    Note over R,H: Ongoing task
    loop Chat while the task is ongoing
        H->>B: Send a message
        B->>F: Save the message with the server time
        F-->>A: Live update
        A-->>R: Message appears in the chat
    end

    H->>B: Mark work as done
    B->>F: Set workDoneAt
    F-->>A: Live update
    A-->>R: Work done badge

    alt Work is finished
        R->>A: Confirm completion
        A->>F: Set the task to COMPLETED
        F-->>B: Live update
        B-->>H: Task completed and the chat becomes read-only
        R->>A: Review the helper and mark the payment as paid
        A->>F: Save the review and the payment status
        H->>B: Review the requester
        B->>F: Save the review
    else Not finished yet
        R->>A: Not finished yet
        A->>F: Clear workDoneAt
        F-->>B: Live update
        B-->>H: Task is Ongoing again, so the helper can mark it as done later
    end
```
