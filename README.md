# LexiNinja / WikiTextModifier

A desktop NLP application for importing real-world text, analyzing it with Apache OpenNLP, and exploring search results through an interactive Java Swing interface.

This repository contains an academic Natural Language Processing project developed as a team effort under the project name `WikiTextModifier`, with `LexiNinja` as the end-user application.

## Project Summary

LexiNinja is designed to help users inspect and search text from external sources with lightweight linguistic analysis. The application supports importing text from a URL or a local `.txt` file, processing that text with OpenNLP, and searching the analyzed content using lexical and linguistic conditions such as:

- exact word matching
- lemma-based matching
- POS-tag filtering
- configurable left/right context windows
- optional case-sensitive search

The project combines web content ingestion, NLP preprocessing, GUI design, and XML export into a single desktop workflow.

## What the Application Does

### 1. Import text from multiple sources
Users can load content from:
- a live web page URL via Jsoup
- a local text file via file picker

Once imported, the source text is displayed in the GUI and used as the basis for downstream analysis.

### 2. Perform NLP analysis with Apache OpenNLP
The application uses bundled OpenNLP models to process English text and produce:
- sentence segmentation
- tokenization
- part-of-speech tagging
- lemmatization

The analyzed representation is reused for interactive search and result rendering.

### 3. Search with linguistic conditions
The UI allows users to search text using combinations of:
- search word
- lemma
- POS tag
- left context size
- right context size
- case sensitivity

Matching results are shown sentence by sentence, with the matched token and its surrounding linguistic information highlighted in the interface.

### 4. Track search history
Each query is stored in a session history panel, allowing users to:
- revisit previous searches
- restore previous search parameters
- re-run earlier queries directly from the GUI

### 5. Export results to XML
The application supports XML export for:
- the current search results
- the full search history from the current session

This makes the project useful not only for exploration but also for structured result persistence.

## Main Features

- Java Swing desktop interface
- URL import using Jsoup
- local file import for `.txt` files
- OpenNLP-based sentence/token/POS/lemma analysis
- combined lexical + linguistic search filters
- context-window exploration around matched tokens
- interactive search history
- XML export for current results and full session history
- packaged runnable JAR with dependencies

## Technical Stack

- Language: Java
- Build tool: Maven
- GUI: Swing
- NLP: Apache OpenNLP
- Web parsing: Jsoup
- Export format: XML (DOM + Transformer APIs)

## Project Structure

```text
NLP_Project/
├── README.md
├── reports/
├── wikitextmodifier-1.0-SNAPSHOT-jar-with-dependencies.jar
└── WikiTextModifier/
    ├── pom.xml
    ├── src/main/java/
    │   ├── Launcher.java
    │   ├── LexiNinja.java
    │   ├── Opennlp.java
    │   └── ImagePanel.java
    ├── src/main/resources/
    │   ├── bannerfinal.png
    │   └── models/
    └── src/test/java/
        └── TestOpennlp.java
```

## Key Components

### `LexiNinja.java`
The main application class. It is responsible for:
- building the GUI
- handling URL and file imports
- managing search input and history
- displaying highlighted search results
- exporting XML outputs

### `Opennlp.java`
Encapsulates the NLP processing pipeline. It loads the OpenNLP models and produces structured token-level linguistic data used by the search workflow.

### `Launcher.java`
Starts the Swing application.

### `ImagePanel.java`
Handles visual banner rendering inside the GUI.

## How to Run

### Option 1: Run the packaged JAR
If you only want to launch the application:

```bash
java -jar wikitextmodifier-1.0-SNAPSHOT-jar-with-dependencies.jar
```

### Option 2: Build from source with Maven
```bash
cd WikiTextModifier
mvn clean package
java -jar target/wikitextmodifier-1.0-SNAPSHOT-jar-with-dependencies.jar
```

## Example Workflow

1. Launch the application
2. Import a web page or local text file
3. Enter a search word and optional lemma/POS conditions
4. Define left/right context window size
5. Review highlighted results in the GUI
6. Export either the current search results or the full session history as XML

## Why This Project Matters

This project demonstrates practical integration across several areas that are relevant for software engineering and NLP-oriented work:
- building end-user desktop applications
- applying pretrained NLP models in a real workflow
- combining web scraping and linguistic analysis
- designing searchable structured representations of text
- exporting processed results in machine-readable form

For a portfolio or CV, the project shows experience with turning NLP concepts into a usable application rather than leaving them as isolated scripts or notebook experiments.

## Team

Group 8:
- Aida Davletova
- Zhaohui Li
- Weibo Tang

## Notes

- `WikiTextModifier` is the project name.
- `LexiNinja` is the application name.
- Project reports are included in the `reports/` directory.
