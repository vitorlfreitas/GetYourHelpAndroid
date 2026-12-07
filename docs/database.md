# ER diagram

```mermaid
erDiagram
    users ||..o| task_drafts : "has a draft on a phone"
    users ||--o{ tasks : "posts"
    users |o--o{ tasks : "helps with"
    tasks ||--o{ messages : "has a chat of"
    users ||--o{ messages : "sends"
    tasks ||--o{ applications : "receives"
    users ||--o{ applications : "sends"
    tasks ||--o| paymentRecords : "paid tasks get"
    users ||--o{ paymentRecords : "pays or is paid"
    tasks ||--o{ reviews : "has up to two"
    users ||--o{ reviews : "writes or receives"
    tasks ||--o{ reports : "is reported in"
    users ||--o{ reports : "files"

    users {
        string uid PK "document id = Firebase Auth uid"
        string displayName
        string email
        string phone "optional"
        string address "optional"
        array helperCategories "category names (task interests)"
        number createdAt
    }
    tasks {
        string id PK "generated document id"
        string ownerId FK "users.uid, the requester"
        string ownerName "copied"
        string title
        string description
        string category "PET_CARE, GARDENING, ..."
        string taskType "PAID or VOLUNTEER"
        number amount "euro, 0 when volunteering"
        array acceptedPaymentMethods "CASH, BANK_TRANSFER"
        string location "area typed by the requester"
        geopoint coordinates "about 100 m, or null"
        number scheduledAt "epoch ms, or null"
        string status "OPEN, ASSIGNED, COMPLETED, CANCELLED"
        string assignedHelperId FK "users.uid, empty until accepted"
        string assignedHelperName "copied"
        string agreedPaymentMethod "empty, method or NOT_APPLICABLE"
        number workDoneAt "epoch ms, or null"
        number editedAt "epoch ms, or null"
        number createdAt "epoch ms"
    }
    messages {
        string id PK "subcollection tasks/{taskId}/messages"
        string senderId FK "users.uid"
        string senderName "copied"
        string text "1 to 1000 characters"
        timestamp sentAt "server time"
    }
    applications {
        string id PK "taskId_helperId"
        string taskId FK "tasks.id"
        string helperId FK "users.uid"
        string helperName "copied"
        string preferredPaymentMethod "method or NOT_APPLICABLE"
        string message "up to 300 characters"
        string status "PENDING, ACCEPTED, DECLINED, WITHDRAWN"
        number createdAt "epoch ms"
    }
    paymentRecords {
        string id PK "generated document id"
        string taskId FK "tasks.id"
        string taskTitle "copied"
        string payerId FK "users.uid, the requester"
        string payeeId FK "users.uid, the helper"
        string otherPartyName "copied"
        number amount "euro"
        string method "CASH or BANK_TRANSFER"
        string status "PENDING or MARKED_PAID"
        number updatedAt "epoch ms"
    }
    reviews {
        string id PK "taskId_reviewerId"
        string taskId FK "tasks.id"
        string taskTitle "copied"
        string reviewerId FK "users.uid"
        string reviewerName "copied"
        string revieweeId FK "users.uid"
        string revieweeName "copied"
        number rating "whole number, 1 to 5"
        string comment "up to 500 characters"
        number createdAt "epoch ms"
    }
    reports {
        string id PK "taskId_reporterId"
        string taskId FK "tasks.id"
        string reporterId FK "users.uid"
        string reason "one of five reasons"
        string details "optional"
        string status "SUBMITTED"
        number createdAt "epoch ms"
    }
    task_drafts {
        TEXT ownerId PK "ON THE PHONE: Room table, users.uid"
        TEXT title
        TEXT description
        TEXT category
        TEXT location
        TEXT taskType
        TEXT amount "as typed"
        TEXT paymentMethods "e.g. CASH,BANK_TRANSFER"
        INTEGER scheduledAt "nullable"
        INTEGER savedAt "epoch ms"
    }
    settings {
        string theme PK "ON THE PHONE: DataStore key, SYSTEM, LIGHT or DARK theme"
    }
```