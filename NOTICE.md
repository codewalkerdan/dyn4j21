# Notice

dyn4j21 is a fork of **dyn4j**, the Java 2D collision detection and physics engine
created by **William Bittle**.

- Original project: https://github.com/dyn4j/dyn4j
- Original website and documentation: https://www.dyn4j.org
- Forked from: dyn4j 6.0.0 (upstream commit `bcf942a`)

The original code is Copyright (c) 2010-2026 William Bittle and is distributed under
the BSD 3-Clause License, reproduced in full in [LICENSE.md](LICENSE.md). The original
copyright headers are kept in every source file derived from dyn4j.

## Changes in this fork

dyn4j21 modernizes the code base from Java 6 to Java 21. Among other changes:

- Maven coordinates changed from `org.dyn4j:dyn4j` to `com.codewalker:dyn4j21`
- Java packages renamed from `org.dyn4j.*` to `com.codewalker.dyn4j21.*`
- Java Platform Module renamed from `org.dyn4j` to `com.codewalker.dyn4j21`
- Requires Java 21 or newer; OSGi bundle metadata removed
- APIs deprecated in dyn4j 6.0.0 removed, and a few small API changes (enums, records,
  sealed types); the simulation algorithms are unchanged

See [RELEASE-NOTES.md](RELEASE-NOTES.md) (v7.0.0) for the full list and a migration guide.
Release notes for earlier versions in that file are from the original dyn4j project.

## Endorsement

dyn4j21 is an independent fork. It is not affiliated with, or endorsed by, William Bittle
or the dyn4j project. In line with the BSD 3-Clause License, the names of the copyright
holder and contributors are not used to endorse or promote this fork.
