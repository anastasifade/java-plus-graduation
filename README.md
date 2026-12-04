# Explore With Me
## EN
Explore With Me is a network for hosting and exploring events together. Users may schedule their own events - paid or unpaid, with an optional participation limit - or search for events planned by other hosts, and request participation in an event of their choice. 
Users can also subscribe to their favorite host so they never miss out on a new event. 

### Services
The application is split into several microservices separated by areas of responsibility:
| Service | Responsibility |
| --- | --- |
| user-service | managing user accounts: creating, viewing, verifying and deleting |
| event-service | managing events, as well as categories and event compilations |
| request-service | managing participation requests: creating and updating request status |
| subscription-service | managing subscriptions: subscribing to users, unsubscribing, viewing subscriptions and user's own subscribers, viewing content by subscriptions |
| stats-server | managing statistics and keeping track of event views |

Besides the microservices, a common module with several submodules has been extracted to hold shared elements:
| Module | Content |
| --- | --- |
| common-core | storing constants utilized by several common modules - extracted as a separate module to avoid circular dependency |
| common-dto | storing shared records |
| common-utils | storing shared business logicc features - exceptions, RestControllerAdvice, custom validation annotations and logging aspect |
| common-client | storing feign error decoder and shared feign clients |

#### Configuration
Each service stores the minimum required configuration locally to boot: 
- `core/{service-name}/src/main/resources/application.yml`
- `stats/stats-server/src/main/resources/application.yml`

The rest of the configuration has been externalized via Spring Cloud Config, and is stored in a directory in `infra/config-server/src/main/resources/config`.

#### Internal API

```mermaid
flowchart LR
  SUB[subscription-service]
  REQ[request-service]
  EVT[event-service]
  USR[user-service]
  STA[stats-server]

  SUB -->|"GET /internal/users/{id}"| USR
  SUB -->|"GET /internal/events/subscriptions"| EVT

  REQ -->|"GET /internal/users/{id}"| USR
  REQ -->|"GET /internal/events/{id}"| EVT

  EVT -->|"GET /internal/users/{id}"| USR
  EVT -->|"GET /internal/requests/count"| REQ
  EVT -->|"POST /hit"| STA
  EVT -->|"GET /stats"| STA
```

##### Stats-Server
Stats server has two internal endpoints:
- `GET /stats` - called by Event service during event enrichment stage, returns hit count per URI - depending on parameters passed, may return total hits or hits by unique ip. Falls back to 0 hits if stats-server is unavailable.
- `POSt /hit` - called by Event service whenever a public GET endpoint is hit on an event. If Stats-Server is unavailable, no hit is saved, Event-Service ignores the failure and continues with the business logic.

Details overview of stats-server API is available in the specifications file: [stats-server specifications](ewm-stats-service-spec.json)

##### User-Service
User service has one internal API endpoint called by Event, Request and Subscription services to fetch user id and name:
- `GET /internal/users/{id}` - returns user details. If User service is unavailable, returns 503 Service Unavailable regardless of the caller regardless of the calling service.

##### Subscription-Service
Subscription service has no interal endpoints exposed to other services, as their logic does not depend on subscriptions. 

##### Request-Service
Request service has one internal endpoint called by Event service:
- `GET /internal/requests/count` - returns amount of confirmed participation requests per event.

The endpoints returned value is used by Event service to calculate availability when filtering by available events. Confirmed request count is also integrated into Event DTOs returned to user.
If Request service is unavailable, fallback factory returns no value, and the number of confirmed participation requests is kept null in Event DTOs.

##### Event-Service
Event service has two internal endpoints:
- `GET /internal/events/subscriptions` - called by Subscription service. Returns a list of events from user's subscriptions. Filtering by event date is supported. Returns 503 if Event service is unavailable.
- `GET /internal/events/{id}` - called by Request service. Returns event details. If Event service is unavailable, 503 is returned.

#### External API

External API is described in detail in the specifications file: [core services specifications](ewm-main-service-spec.json).
