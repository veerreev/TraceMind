# TraceMind — Detailed Implementation Plan

**Project:** TraceMind — AI-Assisted Root Cause Analysis for Distributed Systems  
**Team Size:** 4  
**Plan Version:** 1.1  
**Planning Date:** September 10, 2026  
**Target Initial Release:** November 30, 2026  
**Primary Reference:** TraceMind SRS v1.0

## Version 1.1 Revision Note

This revision keeps the existing architecture, milestone sequence, and core ownership of Members 1–3 unchanged except where frontend ownership is directly affected.

Changes in v1.1:

- Member 4 now owns the basic TraceMind frontend/dashboard.
- Frontend groundwork is distributed across M0–M4 to reduce the M5 integration spike.
- Member 3 retains end-to-end backend integration responsibility but no longer owns UI implementation.
- Dashboard stabilization and final dashboard polish move to Member 4.
- Member 4's effort estimates are increased accordingly while remaining below the core-development workload before v0.1.

---

# 1. Purpose of This Plan

This implementation plan converts the TraceMind SRS into a realistic engineering roadmap for a four-member student team.

The plan has been designed around the following constraints:

- The team has limited prior experience with distributed systems, observability, and machine learning.
- September 21 through approximately October 5 is affected by examinations.
- At least one core member has another major project scheduled for completion around October 15.
- Placement preparation remains a major priority.
- Daily project availability may only average 1–2 hours and may not be consistent.
- Three members will perform most of the technical implementation.
- The fourth member will focus on basic frontend implementation alongside testing, documentation, experiment execution, research bookkeeping, and other lower-risk work.
- The first university evaluation occurs in December 2026.
- A functioning initial version must therefore exist before December rather than being assembled immediately before evaluation.

The target is:

> **TraceMind v0.1 shall be functionally complete by November 30, 2026. December shall primarily be used for stabilization, testing, evaluation, documentation, and demonstration preparation.**

---

# 2. Team Structure

For planning purposes:

| Member | Role |
|---|---|
| **Member 1** | Core Developer A |
| **Member 2** | Core Developer B |
| **Member 3** | Core Developer C |
| **Member 4** | Frontend, QA, Documentation & Research Support |

Members 1–3 have approximately equal technical workload.

Member 4 receives lower-risk tasks overall and owns the basic web frontend, while continuing to handle QA, documentation, and research-support work. Member 4 should still understand the architecture and participate in demonstrations and discussions.

---

# 3. Important Team Principle: No Permanent Technical Silos

The project should **not** be divided permanently as:

```text
Member 1 = Backend
Member 2 = DevOps
Member 3 = ML
Member 4 = Frontend / Documentation only
```

That would create knowledge silos.

Instead, primary ownership will rotate.

A member may own one component during a milestone, but another core member must:

1. review its design;
2. review its pull request;
3. understand its interfaces;
4. be able to explain it during the milestone demonstration.

By the end of the project, Members 1–3 should all understand:

```text
Target Application
      ↓
OpenTelemetry
      ↓
Telemetry Processing
      ↓
Feature Pipeline
      ↓
Anomaly Detection
      ↓
Incident Detection
      ↓
Dependency Graph
      ↓
Root Cause Analysis
      ↓
Dashboard
```

Member 4 should understand the complete flow at a conceptual level and understand frontend-to-backend API integration at an implementation level.

---

# 4. Development Methodology

The team should operate like a small product engineering team.

## 4.1 Git Workflow

Use:

```text
main
 |
 +-- short-lived feature branches
```

Rules:

- `main` must remain runnable.
- No direct feature development on `main`.
- Every meaningful change should go through a pull request.
- At least one other core developer reviews every major PR.
- Large features should be broken into smaller PRs.
- Merge frequently rather than keeping branches open for weeks.

---

## 4.2 Definition of Done

A task is not considered complete merely because the code works on the developer's machine.

A task is complete when:

- implementation is committed;
- basic tests exist;
- another member has reviewed it;
- configuration is documented;
- it runs in the shared development environment;
- errors are handled reasonably;
- relevant documentation is updated.

---

# 5. Communication Structure

## Weekly Engineering Sync

Conduct one 30–45 minute meeting every week.

Discuss:

```text
What was completed?
What is blocked?
What changed architecturally?
What needs integration?
What is planned next?
```

Do not turn this meeting into a lengthy status presentation.

---

## Weekly Integration Demo

Once per week, run the complete system currently available on `main`.

Every member should attend.

This prevents the common student-project problem where:

```text
Member 1's code works
Member 2's code works
Member 3's code works

BUT

nothing works together.
```

---

## Technical Teach-Back

Whenever a member introduces a significant technology or subsystem, that member should spend approximately 15–20 minutes explaining it to the others.

Examples:

```text
Docker networking
OpenTelemetry traces
Isolation Forest
trace/span relationships
feature windowing
dependency graphs
RCA scoring
```

---

# 6. Milestone Overview

| Milestone | Period | Main Objective |
|---|---|---|
| **M0** | Sep 11 – Oct 15 | Prerequisites, architecture and project setup |
| **M1** | Oct 16 – Oct 25 | Distributed test application |
| **M2** | Oct 26 – Nov 4 | Observability and telemetry |
| **M3** | Nov 5 – Nov 13 | Fault injection and experiments |
| **M4** | Nov 14 – Nov 23 | Dataset pipeline and anomaly detection |
| **M5** | Nov 24 – Nov 30 | RCA, incidents, dashboard and v0.1 integration |
| **M6** | Dec 1 – Dec 15 | Buffer, stabilization and evaluation preparation |
| **M7** | Dec 16 – Jan 15 | Research dataset expansion |
| **M8** | Jan 16 – Feb 15 | Research-grade RCA evaluation |
| **M9** | Feb 16 – Mar 15 | Advanced research extension |
| **M10** | Mar 16 – Apr 5 | Final release, paper and presentation |

---

# 7. Workload Summary Before v0.1

Expected focused hours:

| Milestone | Member 1 | Member 2 | Member 3 | Member 4 |
|---|---:|---:|---:|---:|
| M0 | 8 | 8 | 8 | 8 |
| M1 | 12 | 12 | 12 | 8 |
| M2 | 14 | 14 | 14 | 11 |
| M3 | 12 | 12 | 12 | 8 |
| M4 | 14 | 14 | 14 | 10 |
| M5 | 12 | 12 | 10 | 15 |
| **Total** | **72 h** | **72 h** | **70 h** | **60 h** |

These are focused engineering hours, not elapsed calendar hours.

Version 1.1 increases Member 4's pre-v0.1 estimate because frontend implementation is now part of that role. Member 4 still remains below the core-development workload of Members 1–3.

---

# 8. Milestone M0 — Prerequisites and Architecture

**Period:** September 11 – October 15, 2026  
**Completion Target:** October 15  
**Intensity:** Low  
**Buffer built in:** Approximately 2 weeks of the milestone account for exams and other commitments.

## Goal

Every member should understand what TraceMind is supposed to do before serious implementation begins.

No advanced implementation should be attempted yet.

By completion, the team should have:

```text
Architecture
Repositories
Development environment
API contracts
Technology choices
Basic technical understanding
Initial project skeleton
```

---

## Member 1 — Distributed Systems Foundations

**Expected effort:** 8 hours

### Tasks

- [ ] Understand monolith vs microservices.
- [ ] Understand synchronous service-to-service HTTP communication.
- [ ] Learn basic Docker concepts.
- [ ] Learn Docker Compose.
- [ ] Understand container networking.
- [ ] Understand service discovery at a conceptual level.
- [ ] Review REST API design principles.
- [ ] Study timeout, retry and cascading-failure concepts.
- [ ] Help define the target microservice architecture.
- [ ] Create initial Spring Boot service skeleton.

### Teach-back

Explain:

> How a request travels through multiple TraceMind test services.

---

## Member 2 — Observability Foundations

**Expected effort:** 8 hours

### Tasks

- [ ] Understand logs.
- [ ] Understand metrics.
- [ ] Understand distributed traces.
- [ ] Understand traces vs spans.
- [ ] Understand parent and child spans.
- [ ] Understand trace IDs.
- [ ] Understand context propagation.
- [ ] Study OpenTelemetry architecture.
- [ ] Understand application instrumentation.
- [ ] Understand the role of the OpenTelemetry Collector.
- [ ] Draft the telemetry architecture.

### Teach-back

Explain:

> How one user request can be followed across multiple services.

---

## Member 3 — ML Foundations

**Expected effort:** 8 hours

### Tasks

- [ ] Learn basic NumPy usage.
- [ ] Learn basic Pandas usage.
- [ ] Understand features and labels.
- [ ] Understand supervised vs unsupervised learning.
- [ ] Understand train/validation/test datasets.
- [ ] Understand overfitting.
- [ ] Understand precision, recall and F1.
- [ ] Learn basic scikit-learn workflow.
- [ ] Understand anomaly detection conceptually.
- [ ] Study Isolation Forest conceptually.
- [ ] Prepare one small sample ML notebook.

### Teach-back

Explain:

> What training a machine-learning model actually means.

---

## Member 4 — Frontend, Documentation and QA Foundations

**Expected effort:** 8 hours

### Tasks

- [ ] Read and understand the complete SRS.
- [ ] Create requirement tracking sheet.
- [ ] Map major SRS requirements to planned milestones.
- [ ] Create project glossary.
- [ ] Learn basic API testing using Postman or equivalent.
- [ ] Learn basic Git/GitHub workflow.
- [ ] Learn basic React fundamentals: components, props, state, effects, routing.
- [ ] Learn how to consume REST APIs from the browser.
- [ ] Create the initial lightweight frontend project skeleton.
- [ ] Prepare initial testing template.
- [ ] Prepare meeting-notes template.
- [ ] Create initial project documentation structure.

---

## Shared Tasks

- [ ] Confirm technology stack.
- [ ] Confirm repository strategy.
- [ ] Define service boundaries.
- [ ] Define naming conventions.
- [ ] Define coding conventions.
- [ ] Create architecture diagram.
- [ ] Create GitHub issues for M1.
- [ ] Define API contracts before implementation.

---

## Proposed Initial Stack

```text
Microservices       Spring Boot
Analysis/ML         Python
Observability       OpenTelemetry
Database            PostgreSQL
Caching             Redis only if needed
Deployment          Docker Compose
Frontend            React or simple equivalent
ML Library          scikit-learn
Version Control     Git + GitHub
```

---

## Milestone Definition of Done

- [ ] Every member can explain TraceMind end-to-end.
- [ ] Architecture diagram exists.
- [ ] Repository exists.
- [ ] Coding standards exist.
- [ ] Spring Boot skeleton runs.
- [ ] Python environment runs.
- [ ] Docker works on development machines.
- [ ] Initial API contracts are documented.

---

# 9. Milestone M1 — Distributed Test Application

**Period:** October 16 – October 25  
**Completion Target:** October 25  
**Expected effort:** 12 hours per core developer  
**Member 4:** 8 hours

## Goal

Build the distributed application that TraceMind will monitor.

Target:

```text
Client / Load Generator
          ↓
      API Gateway
          ↓
      Order Service
        /        \
       ↓          ↓
 Payment       Inventory
    ↓              ↓
PostgreSQL        optional cache
```

---

## Member 1 — Gateway and Order Flow

### Tasks

- [ ] Implement API Gateway or entry service.
- [ ] Implement Order Service.
- [ ] Define request/response DTOs.
- [ ] Implement Gateway → Order communication.
- [ ] Add health endpoints.
- [ ] Handle basic downstream failures.
- [ ] Containerize owned services.
- [ ] Write unit tests.

---

## Member 2 — Payment and Persistence

### Tasks

- [ ] Implement Payment Service.
- [ ] Configure PostgreSQL.
- [ ] Implement persistence layer.
- [ ] Implement Payment database interaction.
- [ ] Implement basic failure handling.
- [ ] Containerize Payment Service.
- [ ] Write unit tests.
- [ ] Seed development database.

---

## Member 3 — Inventory, Load Generation and Integration

### Tasks

- [ ] Implement Inventory Service.
- [ ] Implement service communication.
- [ ] Build initial traffic/load generator.
- [ ] Create Docker Compose configuration.
- [ ] Configure service networking.
- [ ] Create central project configuration.
- [ ] Verify complete checkout flow.
- [ ] Create integration smoke test.

---

## Member 4 — Frontend Foundation, Test and Documentation

### Tasks

- [ ] Create API test collection.
- [ ] Document every service endpoint.
- [ ] Test successful request paths.
- [ ] Test simple service failure cases.
- [ ] Record defects as GitHub issues.
- [ ] Create the basic dashboard application shell and navigation.
- [ ] Create reusable API-client helpers using the agreed API contracts or mocks.
- [ ] Write "How to Run Development Environment."
- [ ] Verify setup on another machine.

---

## Parallelization Strategy

All three core developers begin immediately using agreed API contracts.

No developer should wait for another service.

Where dependencies are unfinished:

```text
Use mocks
or
temporary stub responses
```

Integration occurs only after individual services satisfy their contracts.

---

## Milestone Definition of Done

- [ ] All services run using Docker Compose.
- [ ] One request passes through at least three services.
- [ ] PostgreSQL is accessed successfully.
- [ ] Load generator can produce repeated requests.
- [ ] Basic failure does not crash unrelated services.
- [ ] Another developer has reviewed every service.
- [ ] Setup is documented.

---

# 10. Milestone M2 — Observability and Telemetry

**Period:** October 26 – November 4  
**Completion Target:** November 4  
**Expected effort:** 14 hours per core developer  
**Member 4:** 11 hours

## Goal

TraceMind must become capable of observing the distributed application.

Required:

```text
Metrics
+
Distributed Traces
+
Service Dependencies
```

Logs remain optional for v0.1.

---

## Member 1 — OpenTelemetry Infrastructure

### Tasks

- [ ] Configure OpenTelemetry Collector.
- [ ] Configure trace export.
- [ ] Configure metric export.
- [ ] Define telemetry development configuration.
- [ ] Verify trace propagation between services.
- [ ] Implement telemetry storage interface.
- [ ] Document collector configuration.
- [ ] Add health monitoring for collector.

---

## Member 2 — Application Instrumentation

### Tasks

- [ ] Instrument Gateway.
- [ ] Instrument Order Service.
- [ ] Instrument Payment Service.
- [ ] Instrument Inventory Service.
- [ ] Ensure trace IDs propagate across HTTP requests.
- [ ] Capture request latency.
- [ ] Capture request count.
- [ ] Capture error rate.
- [ ] Capture selected resource metrics.
- [ ] Test instrumentation overhead informally.

---

## Member 3 — TraceMind Telemetry Backend

### Tasks

- [ ] Implement telemetry ingestion/storage module.
- [ ] Define metric representation.
- [ ] Define trace representation.
- [ ] Implement trace querying.
- [ ] Implement basic service registry.
- [ ] Extract service relationships from traces.
- [ ] Generate initial dependency graph representation.
- [ ] Expose telemetry APIs for dashboard consumption.

---

## Member 4 — Frontend Telemetry Views & Verification

### Tasks

- [ ] Verify telemetry exists for each service.
- [ ] Verify trace IDs remain consistent.
- [ ] Verify span parent-child relationships.
- [ ] Document metric names.
- [ ] Document trace structure.
- [ ] Create telemetry test checklist.
- [ ] Build a basic service-overview view using telemetry APIs.
- [ ] Build a simple metric-card/time-series prototype using a charting library.
- [ ] Prototype dependency-graph rendering using mock or available graph data.
- [ ] Record known limitations.

---

## Cross-Learning Requirement

Member 1 explains collector architecture.

Member 2 demonstrates context propagation.

Member 3 explains how traces become dependency edges.

Each explanation should be short and recorded in project notes.

---

## Milestone Definition of Done

- [ ] Metrics can be collected.
- [ ] Traces can be collected.
- [ ] A request can be followed across services.
- [ ] Service dependencies can be generated.
- [ ] Historical telemetry can be queried.
- [ ] Basic telemetry API exists.
- [ ] System remains usable under normal test traffic.

---

# 11. Milestone M3 — Fault Injection and Experiment Framework

**Period:** November 5 – November 13  
**Completion Target:** November 13  
**Expected effort:** 12 hours per core developer  
**Member 4:** 8 hours

## Goal

Convert the distributed system into a controlled research environment.

The team must be able to deliberately break parts of the application and know exactly what fault was introduced.

---

## Required Initial Faults

```text
F1 — Service termination
F2 — CPU saturation
F3 — Database latency
F4 — Network delay
```

---

## Member 1 — Compute and Service Faults

### Tasks

- [ ] Implement service termination scenario.
- [ ] Implement CPU saturation scenario.
- [ ] Make both faults configurable.
- [ ] Add start/stop scripts.
- [ ] Record fault timestamps.
- [ ] Verify recovery after fault removal.
- [ ] Integrate fault metadata with experiment IDs.

---

## Member 2 — Database and Network Faults

### Tasks

- [ ] Implement artificial database delay.
- [ ] Implement network delay.
- [ ] Make delay parameters configurable.
- [ ] Implement reset/recovery scripts.
- [ ] Verify repeatability.
- [ ] Record fault timing.
- [ ] Document environment requirements.

---

## Member 3 — Experiment Manager

### Tasks

Implement the SRS Experiment concept.

- [ ] Create Experiment entity/model.
- [ ] Generate unique experiment IDs.
- [ ] Store workload configuration.
- [ ] Store injected fault.
- [ ] Store target component.
- [ ] Store ground-truth root cause.
- [ ] Store start/end times.
- [ ] Implement experiment lifecycle:

```text
CREATED
RUNNING
COMPLETED
FAILED
CANCELLED
```

- [ ] Associate telemetry with experiment window.
- [ ] Implement experiment query API.

---

## Member 4 — Experiment Frontend, Execution & QA

### Tasks

- [ ] Create standard experiment procedure.
- [ ] Execute each fault multiple times.
- [ ] Verify ground-truth metadata.
- [ ] Record unexpected behaviour.
- [ ] Build experiment result spreadsheet/table.
- [ ] Add a basic experiment list/detail frontend view using the experiment query API.
- [ ] Document fault commands.
- [ ] Verify reset procedure.

---

## Milestone Definition of Done

The team can execute:

```text
Create Experiment
      ↓
Start Traffic
      ↓
Inject Fault
      ↓
Collect Telemetry
      ↓
Remove Fault
      ↓
Complete Experiment
      ↓
Store Ground Truth
```

Additionally:

- [ ] Four faults are reproducible.
- [ ] Experiments have unique IDs.
- [ ] Ground truth is stored.
- [ ] Telemetry can be associated with an experiment.
- [ ] Failed experiments do not contaminate valid experiments.

---

# 12. Milestone M4 — Dataset and Anomaly Detection

**Period:** November 14 – November 23  
**Completion Target:** November 23  
**Expected effort:** 14 hours per core developer  
**Member 4:** 10 hours

## Goal

Implement TraceMind's first actual intelligence.

The team shall build:

```text
Telemetry
    ↓
Feature Windows
    ↓
Dataset
    ↓
Baseline Detector
    ↓
ML Detector
    ↓
Anomaly Score
```

---

## Member 1 — Data Pipeline and Feature Engineering

### Tasks

- [ ] Implement telemetry windowing.
- [ ] Support an initial window such as 10 seconds.
- [ ] Create feature extraction pipeline.
- [ ] Generate features including:

```text
CPU mean
CPU max
memory usage
request rate
error rate
mean latency
p95 latency
latency change
```

- [ ] Handle missing values.
- [ ] Create dataset exporter.
- [ ] Generate training-ready CSV/structured dataset.
- [ ] Ensure experiment IDs remain attached to samples.
- [ ] Prevent obvious train/test leakage.

---

## Member 2 — Statistical Baseline and Evaluation

### Tasks

- [ ] Implement threshold baseline.
- [ ] Implement z-score or moving deviation baseline.
- [ ] Define anomaly classification interface.
- [ ] Implement evaluation harness.
- [ ] Calculate:

```text
precision
recall
F1
false-positive rate
false-negative rate
```

- [ ] Create confusion matrix generation.
- [ ] Compare performance across faults.
- [ ] Document baseline behaviour.

---

## Member 3 — Machine-Learning Detector

### Tasks

- [ ] Implement scikit-learn training pipeline.
- [ ] Train first ML model.
- [ ] Prefer Isolation Forest initially.
- [ ] Experiment with Random Forest if labelled dataset is sufficient.
- [ ] Implement model serialization.
- [ ] Implement model loading.
- [ ] Implement inference API/module.
- [ ] Generate anomaly scores per service.
- [ ] Track model version.
- [ ] Compare ML detector with statistical baseline.

---

## Member 4 — Frontend Results, Dataset Quality and Results

### Tasks

- [ ] Verify dataset labels.
- [ ] Check experiment IDs.
- [ ] Check obvious missing values.
- [ ] Identify incomplete experiments.
- [ ] Maintain model-result table.
- [ ] Record model parameters.
- [ ] Add basic anomaly/model-result tables or charts to the frontend.
- [ ] Verify that frontend states handle missing, empty, and loading data sensibly.
- [ ] Produce charts for report.
- [ ] Document dataset-generation procedure.

---

## Critical ML Rule

Do **not** randomly split telemetry windows from the same experimental run into both training and testing datasets.

Prefer:

```text
Experiments 1–30 → Training

Experiments 31–40 → Validation

Experiments 41–50 → Testing
```

This reduces data leakage.

---

## Milestone Definition of Done

- [ ] Dataset can be generated automatically.
- [ ] Ground-truth labels exist.
- [ ] Statistical baseline works.
- [ ] At least one ML model works.
- [ ] Model can be saved and loaded.
- [ ] Service anomaly scores can be generated.
- [ ] Baseline and ML results can be compared quantitatively.

---

# 13. Milestone M5 — Incident Detection, RCA and TraceMind v0.1

**Period:** November 24 – November 30  
**Completion Target:** **November 30, 2026**  
**Expected effort:** 12 hours for Members 1–2; approximately 10 hours for Member 3  
**Member 4:** 15 hours

## Goal

Integrate all previously independent components into the first complete version of TraceMind.

Target flow:

```text
Fault
 ↓
Telemetry Change
 ↓
Anomaly Detection
 ↓
Incident Created
 ↓
Affected Services
 ↓
Dependency Analysis
 ↓
Root Cause Ranking
 ↓
Dashboard
```

---

## Member 1 — Incident Engine and RCA Orchestration

### Tasks

- [ ] Implement Incident model.
- [ ] Implement unique incident IDs.
- [ ] Implement incident lifecycle.
- [ ] Associate anomalies with incidents.
- [ ] Determine affected services.
- [ ] Trigger RCA when required.
- [ ] Store RCA predictions.
- [ ] Store prediction ranking.
- [ ] Store model version.
- [ ] Implement incident query APIs.

---

## Member 2 — Dependency-Aware RCA

### Tasks

Implement initial research algorithm.

Potential conceptual score:

```text
RCA Score =
    w1 × anomaly_score
  + w2 × temporal_score
  + w3 × dependency_score
  + w4 × propagation_score
```

Tasks:

- [ ] Implement anomaly-score-only RCA baseline.
- [ ] Determine anomaly start time per service.
- [ ] Implement temporal precedence score.
- [ ] Implement dependency score.
- [ ] Implement basic propagation score.
- [ ] Rank candidate services.
- [ ] Return supporting evidence.
- [ ] Compare prediction against ground truth.
- [ ] Calculate Top-1 RCA accuracy.
- [ ] Calculate Top-3 RCA accuracy.

---

## Member 3 — End-to-End Backend Integration

### Tasks

- [ ] Verify telemetry, incident, experiment and RCA APIs are stable for frontend consumption.
- [ ] Verify anomaly detection → incident creation → RCA execution works end-to-end.
- [ ] Resolve backend response-shape and cross-module integration defects.
- [ ] Provide representative response payloads or fixtures to Member 4.
- [ ] Verify clean startup and complete backend flow.
- [ ] Support frontend integration through API contracts without owning UI implementation.

---

## Member 4 — Basic Frontend & v0.1 Acceptance Testing

### Tasks

Create and integrate the minimum functional dashboard containing:

- [ ] System overview.
- [ ] Service health.
- [ ] Current metrics.
- [ ] Dependency graph.
- [ ] Incident list.
- [ ] Incident details.
- [ ] Root-cause ranking.
- [ ] Supporting evidence.
- [ ] Experiment information.
- [ ] Ground-truth comparison for research runs.
- [ ] Integrate dashboard views with live backend APIs supplied by Members 1–3.
- [ ] Keep the UI deliberately simple and functional; prefer established chart/graph/component libraries over custom frontend infrastructure.

Validate SRS acceptance criteria.

- [ ] Execute end-to-end test.
- [ ] Run all four fault scenarios.
- [ ] Record predicted root cause.
- [ ] Compare predictions with ground truth.
- [ ] Record UI defects.
- [ ] Verify installation documentation.
- [ ] Update SRS traceability matrix.
- [ ] Prepare v0.1 test report.

---

# 14. TraceMind v0.1 Definition

On November 30, the team should be able to demonstrate:

```text
1. Start TraceMind.

2. Start distributed application.

3. Generate normal traffic.

4. Display healthy services.

5. Display metrics.

6. Display distributed traces.

7. Display dependency graph.

8. Start experiment.

9. Inject fault.

10. Observe telemetry changes.

11. Detect anomalous service behaviour.

12. Create incident.

13. Execute RCA.

14. Rank probable root causes.

15. Display evidence.

16. Compare result against known ground truth.
```

---

# 15. SRS Acceptance Criteria Covered by v0.1

By November 30, aim to satisfy:

| SRS Acceptance Criterion | Target |
|---|---|
| AC-001 — 3+ communicating services | Complete |
| AC-002 — Telemetry collection | Complete |
| AC-003 — Distributed traces | Complete |
| AC-004 — Dependency reconstruction | Complete |
| AC-005 — Four controlled faults | Complete |
| AC-006 — Labelled telemetry | Complete |
| AC-007 — Baseline anomaly detection | Complete |
| AC-008 — ML anomaly detection | Complete |
| AC-009 — Identify anomalous services | Complete |
| AC-010 — Baseline RCA | Complete |
| AC-011 — Dependency-aware RCA | Complete |
| AC-012 — Ground-truth comparison | Complete |
| AC-013 — Incident dashboard | Complete |
| AC-014 — Quantitative evaluation | Initial |
| AC-015 — Baseline comparison | Initial |

---

# 16. Milestone M6 — December Stabilization Buffer

**Period:** December 1 – December 15  
**Expected effort:** 8 hours each for Members 1–3  
**Member 4:** 10 hours

## Important Rule

**No major new technology should be introduced during this milestone.**

No:

```text
Kafka
Kubernetes
GNN
Transformer
LLM
```

unless everything else is already stable.

---

## Member 1

- [ ] Fix integration bugs.
- [ ] Improve API validation.
- [ ] Improve backend error handling.
- [ ] Verify restart behaviour.
- [ ] Review security configuration.

---

## Member 2

- [ ] Improve RCA reliability.
- [ ] Fix scoring edge cases.
- [ ] Validate dependency graph behaviour.
- [ ] Improve experiment reproducibility.
- [ ] Measure RCA execution time.

---

## Member 3

- [ ] Improve deployment workflow.
- [ ] Verify full clean-machine installation.
- [ ] Fix backend/API integration issues discovered during dashboard stabilization.

---

## Member 4

- [ ] Fix dashboard bugs.
- [ ] Improve incident visualization.
- [ ] Improve loading/error states.
- [ ] Complete test report.
- [ ] Complete user documentation.
- [ ] Update architecture diagrams.
- [ ] Prepare demonstration steps.
- [ ] Create screenshots.
- [ ] Prepare evaluation evidence.
- [ ] Maintain defect checklist.

---

# 17. December Evaluation Demo

The demo should be rehearsed rather than improvised.

Recommended scenario:

```text
NORMAL SYSTEM
     ↓
show dashboard
     ↓
start experiment
     ↓
inject PostgreSQL delay
     ↓
database latency increases
     ↓
Payment becomes anomalous
     ↓
Order becomes anomalous
     ↓
TraceMind detects incident
     ↓
RCA runs
     ↓
PostgreSQL ranked #1
     ↓
show propagation path
     ↓
show ground truth
```

Have a backup recorded experiment available in case live fault injection behaves unexpectedly.

---

# 18. Milestone M7 — Research Dataset Expansion

**Period:** December 16, 2026 – January 15, 2027  
**Expected effort:** 14 hours per core developer  
**Member 4:** 8 hours

## Goal

Turn the working engineering prototype into a serious experimental platform.

---

## Member 1

- [ ] Automate repeated experiment execution.
- [ ] Improve workload variation.
- [ ] Add one additional fault type.
- [ ] Improve telemetry storage efficiency.
- [ ] Improve experiment isolation.

---

## Member 2

- [ ] Define formal experimental protocol.
- [ ] Expand RCA metrics.
- [ ] Implement Mean Reciprocal Rank if useful.
- [ ] Analyze failure propagation.
- [ ] Improve dependency-based baseline.

---

## Member 3

- [ ] Improve model training pipeline.
- [ ] Compare multiple ML algorithms.
- [ ] Add hyperparameter configuration.
- [ ] Improve model versioning.
- [ ] Analyze feature importance where possible.

---

## Member 4

- [ ] Execute experiment batches.
- [ ] Maintain experiment registry.
- [ ] Verify dataset labels.
- [ ] Record failed/incomplete runs.
- [ ] Maintain research results tables.
- [ ] Begin methodology documentation.

---

# 19. Milestone M8 — Research-Grade RCA Evaluation

**Period:** January 16 – February 15  
**Expected effort:** 16 hours per core developer  
**Member 4:** 10 hours

## Primary Research Question

> Does incorporating service-dependency and temporal information alongside telemetry anomaly scores improve root-cause localization compared with anomaly-score-only methods?

---

## Comparison

Implement and compare:

```text
Method A
Highest anomaly score

Method B
Anomaly + temporal information

Method C
Anomaly + dependency information

Method D
Anomaly + temporal + dependency information
```

---

## Member 1

- [ ] Build evaluation automation.
- [ ] Improve data pipeline reliability.
- [ ] Run performance measurements.
- [ ] Measure analysis latency.
- [ ] Assist with reproducibility infrastructure.

---

## Member 2

- [ ] Own experimental RCA methodology.
- [ ] Refine algorithms.
- [ ] Analyze Top-1 accuracy.
- [ ] Analyze Top-3 accuracy.
- [ ] Analyze failure-specific performance.

---

## Member 3

- [ ] Analyze ML detector quality.
- [ ] Compare ML models.
- [ ] Perform feature ablation.
- [ ] Determine detector impact on RCA.
- [ ] Produce model comparison results.

---

## Member 4

- [ ] Execute standardized test matrix.
- [ ] Maintain result tables.
- [ ] Verify research records.
- [ ] Produce charts.
- [ ] Document experimental procedure.

---

# 20. Milestone M9 — Advanced Research Extension

**Period:** February 16 – March 15

This milestone is optional.

The team should implement **one** advanced direction, not all of them.

Choose based on results.

---

## Option A — Temporal ML

Study sequences such as:

```text
CPU(t-5)
CPU(t-4)
CPU(t-3)
CPU(t-2)
CPU(t-1)
CPU(t)
```

Possible models:

```text
LSTM
Temporal CNN
```

---

## Option B — Graph-Based ML

Represent:

```text
Node = service

Edge = service dependency

Node features =
CPU
memory
latency
error rate
anomaly score
```

Potentially experiment with a small GNN.

---

## Option C — Multimodal Telemetry

Add logs to:

```text
Metrics
+
Traces
+
Dependencies
```

and evaluate whether RCA improves.

---

## Selection Rule

Do not choose an advanced method because it sounds impressive.

Choose it only if the previous experimental results reveal a limitation that the new method might reasonably address.

---

# 21. Milestone M10 — Final Release

**Period:** March 16 – April 5

## Goal

Convert the experimental project into a professional final-year submission.

---

## Member 1

- [ ] Architecture cleanup.
- [ ] Deployment cleanup.
- [ ] Backend refactoring.
- [ ] Final technical documentation.
- [ ] Performance validation.

---

## Member 2

- [ ] Final RCA evaluation.
- [ ] Research result validation.
- [ ] Statistical result interpretation.
- [ ] Limitations analysis.
- [ ] Future research discussion.

---

## Member 3

- [ ] ML pipeline cleanup.
- [ ] Final model packaging.
- [ ] Final integration testing.

---

## Member 4

- [ ] Dashboard polish.
- [ ] Result visualization.
- [ ] Final report formatting.
- [ ] Requirement traceability.
- [ ] Final screenshots.
- [ ] Test report.
- [ ] Presentation support.
- [ ] Demo script.
- [ ] Documentation proof-reading.

---

# 22. Buffer Strategy

Buffers are deliberately placed throughout the plan.

## September–October Buffer

September 21 through approximately October 5 is effectively treated as low-productivity time because of examinations.

Serious development only begins after October 15.

---

## Milestone Buffer

Each milestone should aim to finish core implementation approximately one day before its formal completion date.

The final day should be reserved for:

```text
integration
testing
bug fixes
documentation
```

not primary feature development.

---

## December Buffer

The largest buffer is December itself.

TraceMind v0.1 is targeted for **November 30**, even though the university evaluation is in December.

This provides protection against:

```text
examinations
placement interviews
illness
unexpected bugs
integration failures
unavailable teammates
academic work
```

---

# 23. What Happens if a Milestone Slips?

Do **not** automatically push every future milestone forward.

Reduce scope first.

Example:

Suppose M2 is delayed.

Do not immediately postpone everything.

Instead:

```text
Keep:
metrics
traces
dependency graph

Postpone:
advanced dashboards
extra telemetry metrics
optional logs
```

TraceMind should maintain a working vertical slice rather than accumulating half-built features.

---

# 24. Scope Priority

## P0 — Absolutely Required

```text
Distributed test application
Metrics
Traces
Four faults
Experiments
Dataset generation
Baseline anomaly detection
One ML detector
Dependency graph
Incident detection
Baseline RCA
Dependency-aware RCA
Dashboard
Ground-truth comparison
```

---

## P1 — Important

```text
Historical incident viewing
Model versioning
Experiment filtering
Multiple ML models
Improved feature engineering
More fault types
```

---

## P2 — Optional

```text
Kafka
Kubernetes
GNN
LSTM
Transformer
LLM explanations
automated remediation
cloud deployment
```

If deadlines become difficult, cut P2 completely.

---

# 25. Code Ownership Strategy

Each major module should have:

```text
Primary Owner
+
Secondary Reviewer
```

Suggested ownership rotation:

| Component | Primary | Mandatory Reviewer |
|---|---|---|
| Target services | Member 1 | Member 3 |
| PostgreSQL/infrastructure | Member 2 | Member 1 |
| Docker integration | Member 3 | Member 2 |
| OpenTelemetry collector | Member 1 | Member 2 |
| Instrumentation | Member 2 | Member 3 |
| Telemetry backend | Member 3 | Member 1 |
| Fault injection A | Member 1 | Member 3 |
| Fault injection B | Member 2 | Member 1 |
| Experiment engine | Member 3 | Member 2 |
| Feature pipeline | Member 1 | Member 3 |
| Statistical detector | Member 2 | Member 1 |
| ML detector | Member 3 | Member 2 |
| Incident engine | Member 1 | Member 2 |
| RCA algorithm | Member 2 | Member 3 |
| Dashboard integration | Member 4 | Member 3 |

This creates deliberate cross-learning.

---

# 26. Required Knowledge Sharing

Before a milestone is marked complete, every core member should be able to answer questions about the new system.

Examples after M2:

```text
What is a trace?
What is a span?
How does context propagation happen?
Where does the collector sit?
How does TraceMind discover dependencies?
```

After M4:

```text
What are features?
Why do we window telemetry?
What is training?
What is inference?
Why can train/test leakage happen?
What does precision mean?
What does recall mean?
```

After M5:

```text
What makes an anomaly different from an incident?
What makes an incident different from an experiment?
How does RCA ranking work?
Why does temporal precedence matter?
How are dependencies used?
```

This protects the team during individual viva questions.

---

# 27. Testing Strategy

Testing should occur continuously rather than being postponed until December.

## Unit Tests

For:

```text
feature calculations
RCA score calculation
experiment lifecycle
incident lifecycle
service logic
data transformations
```

## Integration Tests

For:

```text
Gateway → Order
Order → Payment
Order → Inventory
Payment → Database
Telemetry → Collector
Analyzer → Model
Incident → RCA
Backend → Dashboard
```

## End-to-End Tests

Example:

```text
Generate traffic
      ↓
Inject fault
      ↓
Detect anomaly
      ↓
Create incident
      ↓
Run RCA
      ↓
Display prediction
```

## Research Validation

Validate:

```text
fault injected
ground truth correct
experiment complete
telemetry complete
model version known
prediction stored
```

---

# 28. Issue Tracking

Every task larger than approximately 1–2 hours should be represented by an issue.

Suggested issue labels:

```text
backend
observability
ml
rca
experiment
dashboard
testing
documentation
bug
research
P0
P1
P2
```

Milestones should also exist in GitHub corresponding to M0–M10.

---

# 29. Architecture Decision Records

For major technical decisions, create a short ADR.

Examples:

```text
ADR-001 — Why Docker Compose before Kubernetes

ADR-002 — Why Spring Boot for test microservices

ADR-003 — Why OpenTelemetry

ADR-004 — Why Isolation Forest as initial ML model

ADR-005 — How telemetry windows are defined

ADR-006 — How experiment-level train/test splitting works

ADR-007 — RCA scoring strategy
```

Each ADR can be only one or two pages.

This provides excellent academic and engineering documentation.

---

# 30. Weekly Time Expectation After October 15

For Members 1–3:

```text
6–10 focused hours/week
```

is sufficient for the MVP schedule.

This could be:

```text
3 weekdays × ~1 hour
+
one weekend session × 3–4 hours
```

There is no requirement that everyone works every day.

Member 4 can generally target:

```text
4–6 focused hours/week
```

during the MVP phase, with a temporary increase during the final dashboard-integration week. Frontend groundwork is intentionally spread across M0–M4 so that M5 does not become a single large UI build.

---

# 31. Recommended Weekly Pattern

A typical week could operate as follows:

```text
Day 1
Planning / issue assignment

Day 2–4
Independent parallel implementation

Day 5
PR review + integration

Weekend
Longer implementation session
+
full-system demo
+
next milestone preparation
```

The exact days do not matter.

Consistency of integration matters more.

---

# 32. MVP Architecture Boundary

Before December, TraceMind should remain approximately:

```text
                         Load Generator
                              |
                              v
                    Distributed Services
                              |
                              v
                       OpenTelemetry
                              |
                              v
                    Telemetry Collector
                              |
                              v
                     Telemetry Storage
                              |
                    +---------+---------+
                    |                   |
                    v                   v
              Feature Engine      Dependency Graph
                    |
                    v
              Anomaly Detector
                    |
                    +---------+
                              |
                              v
                        Incident Engine
                              |
                              v
                          RCA Engine
                              |
                              v
                          Dashboard
```

Avoid making this unnecessarily more complicated.

---

# 33. Explicitly Deferred Technologies

The team should not feel pressured to include the following before December:

```text
Apache Kafka
Kubernetes
Graph Neural Networks
LSTMs
Transformers
LLM explanations
Elasticsearch
distributed model serving
cloud clusters
automatic remediation
```

These are possible research extensions.

They are **not prerequisites for TraceMind to be a strong project**.

---

# 34. Final November 30 Success Condition

November 30 should end with a tagged release:

```text
tracemind-v0.1
```

A new developer should ideally be able to:

```text
clone repository
      ↓
follow README
      ↓
start Docker environment
      ↓
start TraceMind
      ↓
generate traffic
      ↓
run an experiment
      ↓
inject fault
      ↓
observe incident
      ↓
view root-cause result
```

without requiring one of the original developers to manually repair the environment.

That is the standard the team should aim for.

---

# 35. Final Roadmap Summary

```text
SEP 11 ───────────────────────── OCT 15
          M0
     Learn + Design
     Very low intensity
                |
                v
OCT 16 ───── OCT 25
          M1
   Distributed Application
                |
                v
OCT 26 ───── NOV 4
          M2
       Observability
                |
                v
NOV 5 ────── NOV 13
          M3
   Faults + Experiments
                |
                v
NOV 14 ───── NOV 23
          M4
    ML Anomaly Detection
                |
                v
NOV 24 ───── NOV 30
          M5
 Incidents + RCA + Dashboard
                |
                v
        TRACEMIND v0.1
          NOVEMBER 30
                |
                v
DEC 1 ─────── DEC 15
          M6
 Testing + Evaluation Buffer
                |
                v
DEC ───────── JAN
          M7
      Research Dataset
                |
                v
JAN ───────── FEB
          M8
    Formal RCA Research
                |
                v
FEB ───────── MAR
          M9
  One Advanced Extension
                |
                v
MAR ───────── APR
          M10
 Final Release + Research Paper
```

---

# 36. Guiding Principle

Throughout implementation, the team should repeatedly ask:

> **Does this feature help us observe failures, detect anomalies, understand propagation, identify root causes, or experimentally evaluate our approach?**

If the answer is no, it probably does not belong in the core project.

The team's objective is not to build the largest possible architecture.

The objective is to build a system whose complete behaviour the team genuinely understands.

A smaller TraceMind in which all four members understand:

```text
why the system exists
how requests flow
how telemetry is collected
how data becomes ML features
how anomalies are detected
how incidents are created
how dependencies are discovered
how RCA works
how results are experimentally evaluated
```

is substantially more valuable than a large collection of technologies that nobody on the team fully understands.