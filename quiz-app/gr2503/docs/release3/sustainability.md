# Description of Sustainability
This document evaluates the sustainability aspects of our offline quiz application using the SusAF (Sustainability Awareness Framework) and SusAD (Sustainability Awareness Diagram).

Our analysis focuses on nine key effects that best represent the app’s long-term educational, environmental, and technical impact.

![susAD](images/susAD.png)

### Key effects

**1) Learning & understanding (I1 — Individual/Immediate, +).**
The app promotes intuitive, active learning: instant local feedback and a simple, distraction-light UI help learners see what works and correct mistakes quickly. Because the interface is easy to use, it lowers the barrier to start—and builds the foundation for mastery (I1 → I2). Technical quality directly supports this (T1 → I1).

**2) Mastery & motivation (I2 — Individual/Enabling, +).**
Good learning experiences produce mastery moments. Those small wins make progress visible, grow confidence, and spark the desire to continue. In our model, understanding leads to mastery (I1 → I2), which then creates momentum toward longer-term goals and habits (I2 → I3).

**3) Lifelong learning (I3 — Social/Structural, +).**
When mastery repeats, motivation sustains itself. Learners keep engaging; teachers reuse what works; a positive spiral emerges. This is where short sessions consolidate into a durable learning culture—explicitly downstream of mastery (I2 → I3).

**4) Paper use (M2 — Environmental/Enabling, +).**
Digital quizzes that are easy to reuse reduce printing and physical distribution. The more classes adopt digital reuse, the bigger the environmental gain. In the diagram, this outcome is enabled by simple reuse workflows (E2 → M2).

**5) Resource use (M1 — Environmental/Immediate, +).**
All communication is local: small JSON payloads sent through a lightweight REST API. No external network traffic, telemetry, or background syncing. A minimal dependency set, trimmed runtime image, and simple file I/O keep the footprint modest.

**6) Maintenance (T1 — Technical/Enabling, +).**
A small, well-structured codebase with clear boundaries and few dependencies makes fixes straightforward. Static analysis, formatting, and tests prevent regressions and keep latency low, which directly benefits learning (T1 → I1). Maintenance is also the path to longevity (T1 → T2).

**7) Technological longevity (T2 — Technical/Structural, +).**
The app is designed to stay maintainable and usable over time through simplicity rather than heavy infrastructure. It relies on plain Java, standard libraries, and human-readable JSON files, avoiding complex frameworks or cloud dependencies. The modular separation between the core logic, REST layer, and user interface makes future changes easier. By keeping the codebase small, clear, and well-documented, we can maintain and extend it even as technologies evolve. This practical simplicity supports the app’s economic sustainability (T2 → E1, T2 → E2).

**8) Low operating cost (E1 — Economic/Immediate, +).**
No cloud runtime, sign-ups, or third-party services means a low total cost of ownership for schools and students. This follows from longevity and simplicity (T2 → E1), not short-term cuts.

**9) Easy reuse (E2 — Economic/Enabling, +).**
Reusable quiz files and simple distribution reduce prep and admin time. Saved time can be reinvested in feedback and learning quality (E2 → I1), and the same reuse naturally cuts printing (E2 → M2). Longevity stabilizes reuse over time (T2 → E2).