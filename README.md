# Team Topology Example Repository and ADL
Sandbox containing Sysops Squad code and ADL files for the Team Topology chapter of the Architecture as Code book.

The repository contains the following directories and files:

- `/src` - This directory contains a sample implementation of the Sysops Squad as a monolithic system written in Java. Readers can clone the repository to have humans or agents add or modify code to test the assertions in the ADL.

- `/adl`
  - `teams.adl` - This file contains an example team structure for the Sysops Squad examples in the book using the team-based approach.
  - `roles.adl` - This file contains an example team structure for the Sysops Squad examples in the book using the role-based approach.
  - `repo-based.adl` - This file contains an example team structure for the Sysops Squad examples in the book using the flat repository-based approach.
  - `/structure` - this directory contains the ADL describing the structure of the system, including the domains, subdomains, components, and component dependencies (coupling).

## How To Use
This repository contains Architecture Definition Language (ADL) specific to the Teams Topology part of the Architecture as Code book, as well as corresponding samle code implementing the monolithic Sysops Squad System. 

Readers interested in experimenting with the repository with regards to the ADL assertions and team governance can clone the repository locally and create their own private repository. They can then modify the ADL and experiment by creating new team members and new agents, and create violations to run the ADL against.

### Prompt

- Copy the teams.adl file into the prompt area
- `Prompt` - execute the following ADL file against the repository.

Alternative (without file copy):

- `Prompt` - execute the `/directory-root/adl/teams.adl` file against the repository.

`tip` - because we've included BOTH the team-based and role-based approaches in separate ADL files within the `/adl` directory, when prompting the agent, specify NOT to include the team or role-based adl file. For example:

`Prompt` - execute the `/directory-root/adl/teams.adl` file against the repository, but do not consider or execute the `roles.adl` file.

### Experiment with the sandbox

Readers can modify source files to produce validation errors. One such way is to commit files yourself (outside of teams or roles definitions) or create agents to modify and commit files. The LLM should report a commit violation. Then add the commit author to the `teams.adl` or `roles.adl` file.

Readers can also replicate the examples described in the Team Topology part of the book. 

