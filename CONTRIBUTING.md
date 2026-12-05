# Contributing to FoodBridge 🌉

Thank you for your interest in contributing to FoodBridge! This guide will help you get started.

## Getting Started

1. **Fork** the repository
2. **Clone** your fork
   ```bash
   git clone https://github.com/YOUR_USERNAME/FoodBridge.git
   cd FoodBridge
   ```
3. **Create a branch**
   ```bash
   git checkout -b feature/your-issue-number-description
   ```

## Branch Naming Convention

- `feature/issue-12-donor-registration`
- `fix/issue-5-claim-conflict`
- `docs/issue-7-contributing-guide`

## How to Pick an Issue

1. Go to the [Issues](https://github.com/Mahalakshmi2101/FoodBridge/issues) tab
2. Look for `good first issue` or `Level 1` tags if you're new
3. Comment `I'd like to work on this` on the issue
4. Wait for the maintainer to assign it to you
5. Only start coding after assignment

## Setup Instructions

**Prerequisites:**
- Java 17+
- Maven 3.8+
- MySQL 8+
- IDE (IntelliJ / Eclipse / VS Code)

**Steps:**
1. Clone the repo
2. Create a MySQL database named `foodbridge`
3. Copy `application.properties.example` to `application.properties` and fill your DB credentials
4. Run `mvn spring-boot:run`

## Submitting a PR

1. Make sure your code compiles and runs
2. Write clear commit messages

feat: add donor registration endpoint (#1)
fix: resolve claim conflict on concurrent requests (#5)

3. Push to your fork and open a Pull Request
4. Link the issue in your PR description: `Closes #12`
5. Wait for review — do not merge your own PR

## Code Style

- Follow standard Java naming conventions
- Add comments for complex logic (especially Haversine calculations)
- No unused imports
- Each PR should address exactly one issue

## Need Help?

Open a [Discussion](https://github.com/Mahalakshmi2101/FoodBridge/discussions) or comment on the issue.
