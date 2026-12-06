# AI Usage
I used Claude (Anthropic) as an assistant during development of this app, and GitHub Copilot for commit messages. This note describes what AI was used for and how I checked its output.

## CA1
- Breaking the assignment into GitHub issues, and aligning them with the approach taught in the labs.
- UI polish (issue #9): suggested Material 3 versions of the components and moving hard-coded text into `strings.xml`.
- UML diagrams: generated the Mermaid class, use case and sequence diagrams in `docs/uml.md` from the final code.
- Created a README template.
- GitHub Copilot was used to generate most of the commit messages.
- Some bug fixing I wasn't able to resolve on my own. I reviewed the code, and only committed it after building and testing it on my device.

## CA2
- Broke the work into GitHub issues, one feature per issue and branch.
- **Steam API:** helped me choose the Steam Web API, explained the endpoints (`ResolveVanityURL`, `GetPlayerSummaries`, `GetOwnedGames`, `GetAnimatedAvatar`)
- **Documentation:** drafted this file, the README, the updated UML diagrams and the self-assessment comments, which I reviewed and edited.