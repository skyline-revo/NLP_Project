import java.awt.Dimension;
import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JLabel;
import java.awt.BorderLayout;
import javax.swing.JTextField;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.border.TitledBorder;
import org.jsoup.Jsoup;
import java.io.File;
import java.io.FileReader;
import java.io.BufferedReader;
import java.io.IOException;
import javax.swing.text.StyledDocument;
import javax.swing.text.Style;
import javax.swing.text.StyleConstants;
import java.util.Map;
import java.util.HashMap;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import java.util.Set;
import java.util.HashSet;


public class LexiNinja {

    private final JFrame frame;
    private final JTextField urlField;
    private final JButton UrlButton;
    private final JButton fileButton;
    private final JTextPane textArea;
    private final JButton searchButton;
    private JTextField searchWordField;
    private final JTextField leftNeighborField;
    private final JTextField rightNeighborField;
    private final JCheckBox caseSensitiveCheckBox;
    private final JTextField lemmaSearchField;
    private final JComboBox<String> posComboBox;
    private String originalSourceText = "";
    private final DefaultListModel<String> historyModel;
    private Map<String, SearchCondition> historyMap = new HashMap<>();
    private final List<List<SentenceResult>> sessionSearchResults = new ArrayList<>();
    private boolean firstImport = true;
    private final Set<String> seenSentenceHashes = new HashSet<>();
    private List<SentenceResult> currentSearchResults = new ArrayList<>();
    public LexiNinja() {
        //basic set up
        frame = new JFrame("LexiNinja");
        //set up closing
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        //set up size for window
        frame.setSize(1500, 1000);
        //set up showing the window
        frame.setVisible(true);

        //set up display in the center of your screen;
        frame.setLocationRelativeTo(null);

        //set up the top section (NorthPart
        frame.setLayout(new BorderLayout());

        JPanel NorthPart = new JPanel();
        NorthPart.setLayout(new BorderLayout());

        // Create our custom ImagePanel to show the banner. This panel handles the resizing.
        ImagePanel bannerPanel = new ImagePanel("bannerfinal.png");
        bannerPanel.setPreferredSize(new Dimension(800, 150)); // starting size of the pic
        NorthPart.add(bannerPanel, BorderLayout.CENTER);// Add the banner to the CENTER.

        JPanel urlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        urlPanel.setBorder(BorderFactory.createEmptyBorder(10, 80, 10, 10));

        JLabel introLabel = new JLabel("Please enter the source that you want to analyze 👉");
        urlField = new JTextField();
        urlField.setPreferredSize(new Dimension(700, 20));
        UrlButton = new JButton("Import URL");
        fileButton = new JButton("Import File");
        // create "i" button
        JButton infoButton = new JButton(" ❓");
        infoButton.setToolTipText("Click for instructions"); // Add a tooltip

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0)); // FlowLayout for buttons
        buttonPanel.add(fileButton);
        buttonPanel.add(UrlButton);
        buttonPanel.add(infoButton);


        urlPanel.add(introLabel, BorderLayout.WEST);
        urlPanel.add(urlField, BorderLayout.CENTER);
        urlPanel.add(buttonPanel, BorderLayout.EAST);
        NorthPart.add(urlPanel, BorderLayout.SOUTH);
        frame.add(NorthPart, BorderLayout.NORTH);
        //End of top section setup
        // set up text area
        textArea = new JTextPane();
        //user cant do editing
        textArea.setEditable(false);
        // resize with window
        JScrollPane scrollPane = new JScrollPane(textArea);
        frame.add(scrollPane, BorderLayout.CENTER);
        // WEST panel redesign
        JPanel westPanel = new JPanel();
        westPanel.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 20));
        westPanel.setLayout(new BoxLayout(westPanel, BoxLayout.Y_AXIS));
        westPanel.setPreferredSize(new Dimension(400, 900));
        //word that you want to search
        searchWordField = new JTextField(20);
        searchWordField.setFont(new Font("Arial", Font.PLAIN, 18));
        //  "Search Word"
        JPanel searchBlockPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 10));

        TitledBorder searchBorder = BorderFactory.createTitledBorder("Search Word");
        searchBorder.setTitleFont(new Font("Arial", Font.BOLD, 20));
        searchBlockPanel.setBorder(searchBorder);

        searchWordField = new JTextField(20);
        searchWordField.setFont(new Font("Arial", Font.PLAIN, 18));
        searchBlockPanel.add(searchWordField);
        westPanel.add(searchBlockPanel);

        JPanel lemmaPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        TitledBorder lemmaBorder = BorderFactory.createTitledBorder("The Word's Lemma");
        lemmaBorder.setTitleFont(new Font("Arial", Font.BOLD, 20));
        lemmaPanel.setBorder(lemmaBorder);

        lemmaSearchField = new JTextField(20);
        lemmaSearchField.setFont(new Font("Arial", Font.PLAIN, 18));

        lemmaPanel.add(lemmaSearchField);

        westPanel.add(lemmaPanel);

        JLabel posLabel = new JLabel("POS Tag:");
        posLabel.setFont(new Font("Arial", Font.BOLD, 18));
        String[] posTags = {"Null","ADJ", "ADP", "ADV", "AUX", "CCONJ", "DET", "INTJ", "NOUN",
                "NUM", "PART", "PRON", "PROPN", "PUNCT", "SCONJ", "SYM", "VERB"};
        posComboBox = new JComboBox<>(posTags);
        posComboBox.setPreferredSize(new Dimension(350, 60));
        JPanel posDropDownPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        posDropDownPanel.add(posLabel);
        posDropDownPanel.add(posComboBox);
        posDropDownPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        westPanel.add(posDropDownPanel);

        JLabel nighborlabel = new JLabel("Left/Right Context");
        nighborlabel.setFont(new Font("Arial", Font.BOLD, 25));
        nighborlabel.setFont(new Font("Arial", Font.BOLD, 15));

        westPanel.add(nighborlabel);
        JPanel neighborPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        neighborPanel.add(new JLabel("Left:"));
        leftNeighborField = new JTextField("0", 5);
        //leftNeighborField.setPreferredSize(new Dimension(40, 30));
        neighborPanel.add(leftNeighborField);
        neighborPanel.add(new JLabel("Right:"));
        rightNeighborField = new JTextField("0", 5);
        //rightNeighborField.setPreferredSize(new Dimension(40, 30));
        neighborPanel.add(rightNeighborField);
        westPanel.add(neighborPanel);

        caseSensitiveCheckBox = new JCheckBox("Case Sensitive");
        caseSensitiveCheckBox.setFont(new Font("Arial", Font.PLAIN, 20));
        JPanel casePanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        casePanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        casePanel.add(caseSensitiveCheckBox);
        westPanel.add(casePanel);

        frame.add(westPanel, BorderLayout.WEST);

        // Add EAST panel
        JPanel eastPanel = new JPanel();
        eastPanel.setLayout(new BorderLayout());
        eastPanel.setPreferredSize(new Dimension(300, 600));

        // instructions section
        infoButton.addActionListener(e -> {
            String instructions = "1.Please enter the text source on the Top (URL or a local .txt file).\n\n" +
                    "2.Input the word you want to search and set your desired conditions on the left section.\n\n" +
                    "3.Then click the \"Search with Conditions\" button at the bottom to see the results.\n\n" +
                    "4.Click history bar to see your previous search(changing search source will clear the history).\n\n" +
                    "5.Click \"Export as XML\"to save your search results to XML file.";

            JOptionPane.showMessageDialog(frame, instructions, "How to Use LexiNinja", JOptionPane.INFORMATION_MESSAGE);
        });

        // history search section
        historyModel = new DefaultListModel<>();
        JList<String> historyList = new JList<>(historyModel);
        JScrollPane historyScroll = new JScrollPane(historyList);
        TitledBorder historyBorder = BorderFactory.createTitledBorder("search history");
        historyBorder.setTitleFont(new Font("Arial", Font.BOLD, 18));
        historyScroll.setBorder(historyBorder);

        JPanel eastContentPanel = new JPanel();
        eastContentPanel.setLayout(new BoxLayout(eastContentPanel, BoxLayout.Y_AXIS));
        eastContentPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        eastContentPanel.add(historyScroll);

        eastPanel.add(eastContentPanel, BorderLayout.CENTER);
        frame.add(eastPanel, BorderLayout.EAST);

        // Add SOUTH panel
        JPanel southPanel = new JPanel(new BorderLayout());

        searchButton = new JButton("Search with Conditions");
        searchButton.setFont(new Font("Arial", Font.BOLD, 20));
        searchButton.setPreferredSize(new Dimension(300, 80));
        JPanel searchButtonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchButtonPanel.setBorder(BorderFactory.createEmptyBorder(0, 50, 0, 0));
        searchButtonPanel.add(searchButton);
        southPanel.add(searchButtonPanel, BorderLayout.WEST);

        JButton centerButton = new JButton("Save this search to XML 👉");
        centerButton.setFont(new Font("Arial", Font.BOLD, 15));
        centerButton.setPreferredSize(new Dimension(220, 80));
        // New Button: Save All History
        JButton saveAllHistoryButton = new JButton("Save All History to XML 👉");
        saveAllHistoryButton.setFont(new Font("Arial", Font.BOLD, 15));
        saveAllHistoryButton.setPreferredSize(new Dimension(220, 80));
        JPanel centerBtnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        centerBtnPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 5));
        centerBtnPanel.add(centerButton);
        centerBtnPanel.add(saveAllHistoryButton);
        southPanel.add(centerBtnPanel, BorderLayout.CENTER);

        southPanel.setPreferredSize(new Dimension(1200, 100));
        frame.add(southPanel, BorderLayout.SOUTH);

        //read the URL using lambda expression
        UrlButton.addActionListener(e -> {
            if (!firstImport) {
                int confirm = JOptionPane.showConfirmDialog(
                        frame,
                        "Importing a new URL will clear your current search history.\nDo you want to continue?",
                        "Warning: Clear History",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.WARNING_MESSAGE
                );
                if (confirm != JOptionPane.YES_OPTION) {
                    return;
                }
            }
            String url = urlField.getText();
            try {
                org.jsoup.nodes.Document doc = Jsoup.connect(url).get();
                String text = doc.body().text();
                this.originalSourceText = text;
                this.textArea.setText(text);
                this.analyzedData = null;
                historyModel.clear();
                historyMap.clear();
                sessionSearchResults.clear();
                firstImport = false;
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, "Failed to load URL. Please try again.", "Error", JOptionPane.ERROR_MESSAGE);

            }
        });
        //read the file using lambda expression
        fileButton.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            FileNameExtensionFilter filter = new FileNameExtensionFilter("Text Files", "txt");
            fileChooser.setFileFilter(filter);
            int result = fileChooser.showOpenDialog(frame);
            if (result == JFileChooser.APPROVE_OPTION) {
                if (!firstImport) {
                    int confirm = JOptionPane.showConfirmDialog(
                            frame,
                            "Importing a new file will clear your current search history.\nDo you want to continue?",
                            "Warning: Clear History",
                            JOptionPane.YES_NO_OPTION,
                            JOptionPane.WARNING_MESSAGE
                    );
                    if (confirm != JOptionPane.YES_OPTION) {
                        return;
                    }
                }
                File file = fileChooser.getSelectedFile();
                String filePath = file.getAbsolutePath();
                urlField.setText(filePath);
                try (BufferedReader br = new BufferedReader(new FileReader(file))) {
                    StringBuilder sb = new StringBuilder();
                    String line;
                    while ((line = br.readLine()) != null) {
                        sb.append(line).append("\n");
                    }
                    String text = sb.toString();
                    this.originalSourceText = text;
                    this.textArea.setText(text);
                    this.analyzedData = null;
                    historyModel.clear();
                    historyMap.clear();
                    sessionSearchResults.clear();
                    firstImport = false;
                } catch (IOException ex) {
                    JOptionPane.showMessageDialog(frame, "Failed to load URL. Please try again.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        searchButton.addActionListener(e -> searchWithConditions());
        historyList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                String selected = historyList.getSelectedValue();
                if (selected != null) {
                    String cleanKey = selected.contains(" | Matches:") ? selected.split(" \\| Matches:")[0] : selected;
                    SearchCondition cond = historyMap.get(cleanKey);
                    if (cond != null) {
                        searchWordField.setText(cond.word);
                        lemmaSearchField.setText(cond.lemma);
                        posComboBox.setSelectedItem(cond.pos);
                        leftNeighborField.setText(String.valueOf(cond.left));
                        rightNeighborField.setText(String.valueOf(cond.right));

                        searchWithConditions();
                    }
                }
            }
        });
        // ActionListener for the "Export as XML" button
        centerButton.addActionListener(e -> {
            if (currentSearchResults == null || currentSearchResults.isEmpty()) {
                JOptionPane.showMessageDialog(frame, "No search results to export.", "Info", JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("Save Current Results as XML");
            fileChooser.setFileFilter(new FileNameExtensionFilter("XML Files", "xml"));

            int userSelection = fileChooser.showSaveDialog(frame);

            if (userSelection == JFileChooser.APPROVE_OPTION) {
                File fileToSave = fileChooser.getSelectedFile();
                if (!fileToSave.getAbsolutePath().endsWith(".xml")) {
                    fileToSave = new File(fileToSave.getAbsolutePath() + ".xml");
                }

                try {
                    DocumentBuilderFactory docFactory = DocumentBuilderFactory.newInstance();
                    DocumentBuilder docBuilder = docFactory.newDocumentBuilder();

                    Document doc = docBuilder.newDocument();
                    Element rootElement = doc.createElement("searchSession");
                    doc.appendChild(rootElement);

                    Element searchElement = doc.createElement("search");
                    rootElement.appendChild(searchElement);

                    for (SentenceResult sentenceResult : currentSearchResults) {
                        Element resultElement = doc.createElement("result");
                        searchElement.appendChild(resultElement);

                        String searchToken = searchWordField.getText().trim();
                        String searchLemma = lemmaSearchField.getText().trim();
                        String searchPOS = posComboBox.getSelectedItem().toString();
                        boolean caseSensitive = caseSensitiveCheckBox.isSelected();
                        int left = Integer.parseInt(leftNeighborField.getText().trim());
                        int right = Integer.parseInt(rightNeighborField.getText().trim());

                        String filtered = generateFilteredSentence(
                                sentenceResult,
                                searchToken,
                                searchLemma,
                                searchPOS,
                                caseSensitive,
                                left,
                                right
                        );

                        Element sentenceElement = doc.createElement("sentence");
                        sentenceElement.appendChild(doc.createTextNode(filtered));
                        resultElement.appendChild(sentenceElement);
                        List<TokenInfo> contextTokens = getContextTokens(
                                sentenceResult,
                                searchToken,
                                searchLemma,
                                searchPOS,
                                caseSensitive,
                                left,
                                right
                        );

                        Element tokensElement = doc.createElement("tokens");
                        resultElement.appendChild(tokensElement);

                        for (TokenInfo tk : contextTokens) {
                            Element tokenElement = doc.createElement("token");
                            tokenElement.setAttribute("pos", tk.pos);
                            tokenElement.setAttribute("lemma", tk.lemma);
                            tokenElement.appendChild(doc.createTextNode(tk.token));
                            tokensElement.appendChild(tokenElement);
                        }
                    }

                    TransformerFactory transformerFactory = TransformerFactory.newInstance();
                    Transformer transformer = transformerFactory.newTransformer();
                    transformer.setOutputProperty(OutputKeys.INDENT, "yes");
                    DOMSource source = new DOMSource(doc);
                    StreamResult result = new StreamResult(fileToSave);

                    transformer.transform(source, result);

                    JOptionPane.showMessageDialog(frame, "Current search results saved to " + fileToSave.getAbsolutePath(), "Success", JOptionPane.INFORMATION_MESSAGE);

                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(frame, "Failed saving current results to XML file. Please try again.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        saveAllHistoryButton.addActionListener(e -> {
            if (historyModel.isEmpty()) {
                JOptionPane.showMessageDialog(frame, "No search history to save.", "Info", JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("Save Full History as XML");
            fileChooser.setFileFilter(new FileNameExtensionFilter("XML Files", "xml"));

            int userSelection = fileChooser.showSaveDialog(frame);

            if (userSelection == JFileChooser.APPROVE_OPTION) {
                File fileToSave = fileChooser.getSelectedFile();
                if (!fileToSave.getAbsolutePath().endsWith(".xml")) {
                    fileToSave = new File(fileToSave.getAbsolutePath() + ".xml");
                }

                try {
                    DocumentBuilderFactory docFactory = DocumentBuilderFactory.newInstance();
                    DocumentBuilder docBuilder = docFactory.newDocumentBuilder();

                    Document doc = docBuilder.newDocument();
                    Element rootElement = doc.createElement("fullSearchHistory");
                    doc.appendChild(rootElement);

                    for (int i = 0; i < historyModel.size(); i++) {
                        String historyEntry = historyModel.get(i);
                        String cleanKey = historyEntry.contains(" | Matches:") ? historyEntry.split(" \\| Matches:")[0] : historyEntry;
                        SearchCondition cond = historyMap.get(cleanKey);

                        Element searchElement = doc.createElement("search");
                        rootElement.appendChild(searchElement);

                        if (cond != null) {
                            List<SentenceResult> searchResultList = i < sessionSearchResults.size() ? sessionSearchResults.get(i) : new ArrayList<>();

                            for (SentenceResult sentenceResult : searchResultList) {
                                Element resultElement = doc.createElement("result");
                                searchElement.appendChild(resultElement);

                                String filtered = generateFilteredSentence(
                                        sentenceResult,
                                        cond.word,
                                        cond.lemma,
                                        cond.pos,
                                        cond.caseSensitive,
                                        cond.left,
                                        cond.right
                                );

                                Element sentenceElement = doc.createElement("sentence");
                                sentenceElement.appendChild(doc.createTextNode(filtered));
                                resultElement.appendChild(sentenceElement);

                                List<TokenInfo> contextTokens = getContextTokens(
                                        sentenceResult,
                                        cond.word,
                                        cond.lemma,
                                        cond.pos,
                                        cond.caseSensitive,
                                        cond.left,
                                        cond.right
                                );

                                Element tokensElement = doc.createElement("tokens");
                                resultElement.appendChild(tokensElement);

                                for (TokenInfo tk : contextTokens) {
                                    Element tokenElement = doc.createElement("token");
                                    tokenElement.setAttribute("pos", tk.pos);
                                    tokenElement.setAttribute("lemma", tk.lemma);
                                    tokenElement.appendChild(doc.createTextNode(tk.token));
                                    tokensElement.appendChild(tokenElement);
                                }
                            }
                        } else {
                            searchElement.setAttribute("missing", "true");
                            searchElement.setAttribute("historyKey", cleanKey);
                        }
                    }

                    TransformerFactory transformerFactory = TransformerFactory.newInstance();
                    Transformer transformer = transformerFactory.newTransformer();
                    transformer.setOutputProperty(OutputKeys.INDENT, "yes");
                    DOMSource source = new DOMSource(doc);
                    StreamResult result = new StreamResult(fileToSave);

                    transformer.transform(source, result);

                    JOptionPane.showMessageDialog(frame, "Full search history saved to " + fileToSave.getAbsolutePath(), "Success", JOptionPane.INFORMATION_MESSAGE);

                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(frame, "Failed saving full history to XML file. Please try again.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
    }

    private final Opennlp opennlp = new Opennlp();
    private List<SentenceResult> analyzedData;

    public void searchWithConditions() {
        String searchWord = searchWordField.getText().trim();
        String selectedPos = posComboBox.getSelectedItem().toString();
        String selectedLemma = lemmaSearchField.getText().trim();
        boolean caseSensitive = caseSensitiveCheckBox.isSelected();

        int left = 10;
        int right = 10;

        try {
            String leftText = leftNeighborField.getText().trim();
            String rightText = rightNeighborField.getText().trim();
            if (!leftText.isEmpty()) {
                left = Integer.parseInt(leftText);
            }
            if (!rightText.isEmpty()) {
                right = Integer.parseInt(rightText);
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(frame, "Left/Right must be numbers.");
            return;
        }

        //Modify the entry check to allow searching by just lemma
        if (searchWord.isEmpty() && selectedLemma.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "Please enter a Search Word or a Lemma.");
            return;
        }

        // Use the stored original text for searching
        String rawText = this.originalSourceText;
        if (rawText.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "Please import a file or URL first.");
            return;
        }

        // Only analyze if it's a new text
        if (analyzedData == null || !rawText.equals(textArea.getText())) {
            analyzedData = opennlp.analyzeStruct(rawText);
        }

        textArea.setText("");
        StyledDocument doc = textArea.getStyledDocument();
        Style defaultStyle = textArea.addStyle("default", null);
        Style highlightStyle = textArea.addStyle("highlight", null);
        StyleConstants.setBackground(highlightStyle, Color.MAGENTA);

        int matchCount = 0;
        int sentenceIndex = 1;

        for (SentenceResult sentence : analyzedData) {
            List<TokenInfo> tokens = sentence.tokens;

            for (int i = 0; i < tokens.size(); i++) {
                TokenInfo t = tokens.get(i);

                //Replace the old matching logic with the new, flexible one
                boolean wordMatches = true;
                boolean lemmaMatches = true;
                boolean posMatches = true;

                if (!searchWord.isEmpty()) {
                    wordMatches = caseSensitive ? t.token.equals(searchWord) : t.token.equalsIgnoreCase(searchWord);
                }

                if (!selectedLemma.isEmpty()) {
                    lemmaMatches = t.lemma.equalsIgnoreCase(selectedLemma);
                }

                if (!selectedPos.equals("Null")) {
                    posMatches = t.pos.equals(selectedPos);
                }

                if (wordMatches && lemmaMatches && posMatches) {
                    matchCount++;
                    int start = Math.max(0, i - left);
                    int end = Math.min(tokens.size(), i + right + 1);

                    try {
                        doc.insertString(doc.getLength(), "Sentence " + sentenceIndex + ": ", defaultStyle);
                        for (int j = start; j < end; j++) {
                            TokenInfo tk = tokens.get(j);
                            if (j >= start && j < end && tk.token.equalsIgnoreCase(searchWord) && !searchWord.isEmpty() || (tk.lemma.equalsIgnoreCase(selectedLemma) && !selectedLemma.isEmpty())) {
                                doc.insertString(doc.getLength(), tk.token + " ", highlightStyle);
                            } else {
                                doc.insertString(doc.getLength(), tk.token + " ", defaultStyle);
                            }
                        }
                        doc.insertString(doc.getLength(), "\n", defaultStyle);

                        doc.insertString(doc.getLength(), "Lemmas: ", defaultStyle);
                        for (int j = start; j < end; j++) {
                            TokenInfo tk = tokens.get(j);
                            if (j >= start && j < end && tk.token.equalsIgnoreCase(searchWord) && !searchWord.isEmpty() || (tk.lemma.equalsIgnoreCase(selectedLemma) && !selectedLemma.isEmpty())) {
                                doc.insertString(doc.getLength(), tk.lemma + " ", highlightStyle);
                            } else {
                                doc.insertString(doc.getLength(), tk.lemma + " ", defaultStyle);
                            }
                        }
                        doc.insertString(doc.getLength(), "\n", defaultStyle);

                        doc.insertString(doc.getLength(), "POS Tags: ", defaultStyle);
                        for (int j = start; j < end; j++) {
                            TokenInfo tk = tokens.get(j);
                            if (j >= start && j < end && tk.token.equalsIgnoreCase(searchWord) && !searchWord.isEmpty() || (tk.lemma.equalsIgnoreCase(selectedLemma) && !selectedLemma.isEmpty())) {
                                doc.insertString(doc.getLength(), tk.pos + " ", highlightStyle);
                            } else {
                                doc.insertString(doc.getLength(), tk.pos + " ", defaultStyle);
                            }
                        }
                        doc.insertString(doc.getLength(), "\n\n", defaultStyle);
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(frame,
                                "An error occurred while displaying search results:\n" + ex.getMessage(),
                                "Display Error",
                                JOptionPane.ERROR_MESSAGE);
                    }
                    break; // Found a match in this sentence, move to the next sentence
                }
            }

            sentenceIndex++;
        }
        SearchCondition cond = new SearchCondition(searchWord, selectedLemma, selectedPos, left, right,caseSensitive);
        String key = cond.toString();
        if (!historyMap.containsKey(key)) {
            historyMap.put(key, cond);
            String displayKey = key + " | Matches: " + matchCount;
            historyModel.addElement(displayKey);
        }


        try {
            doc.insertString(0, matchCount + " match(es) found:\n\n", defaultStyle);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(frame,
                    "An error occurred while displaying match count:\n" + ex.getMessage(),
                    "Display Error",
                    JOptionPane.ERROR_MESSAGE);
        }
        textArea.setCaretPosition(0); // Move cursor to the top
        // After displaying the results, collect the matched sentences for XML export.
        List<SentenceResult> currentSearchMatches = new ArrayList<>();
        if (matchCount > 0) {
            for (SentenceResult sentence : analyzedData) {
                for (TokenInfo t : sentence.tokens) {
                    boolean wordMatches = true;
                    boolean lemmaMatches = true;
                    boolean posMatches = true;

                    if (!searchWord.isEmpty()) {
                        wordMatches = caseSensitive ? t.token.equals(searchWord) : t.token.equalsIgnoreCase(searchWord);
                    }
                    if (!selectedLemma.isEmpty()) {
                        lemmaMatches = t.lemma.equalsIgnoreCase(selectedLemma);
                    }
                    if (!selectedPos.equals("Null")) {
                        posMatches = t.pos.equals(selectedPos);
                    }

                    if (wordMatches && lemmaMatches && posMatches) {
                        currentSearchMatches.add(sentence);
                        break;
                    }
                }
            }
        }
        currentSearchResults.clear();
        currentSearchResults.addAll(currentSearchMatches);
        sessionSearchResults.add(currentSearchMatches);
    }
    private String generateFilteredSentence(SentenceResult sentenceResult, String tokenQuery, String lemmaQuery, String posQuery, boolean caseSensitive, int left, int right) {
        List<TokenInfo> tokens = sentenceResult.tokens;
        StringBuilder filtered = new StringBuilder();

        for (int i = 0; i < tokens.size(); i++) {
            TokenInfo tk = tokens.get(i);
            boolean match = true;

            if (!tokenQuery.isEmpty()) {
                match = caseSensitive ? tk.token.equals(tokenQuery) : tk.token.equalsIgnoreCase(tokenQuery);
            }

            if (!lemmaQuery.isEmpty()) {
                match = match && tk.lemma.equalsIgnoreCase(lemmaQuery);
            }

            if (!posQuery.equals("Null")) {
                match = match && tk.pos.equalsIgnoreCase(posQuery);
            }

            if (match) {
                int start = Math.max(0, i - left);
                int end = Math.min(tokens.size(), i + right + 1);
                for (int j = start; j < end; j++) {
                    filtered.append(tokens.get(j).token).append(" ");
                }
                break;
            }
        }

        return filtered.toString().trim();

    }
    private List<TokenInfo> getContextTokens(SentenceResult sentenceResult, String tokenQuery, String lemmaQuery, String posQuery, boolean caseSensitive, int left, int right) {
        List<TokenInfo> tokens = sentenceResult.tokens;

        for (int i = 0; i < tokens.size(); i++) {
            TokenInfo tk = tokens.get(i);
            boolean match = true;

            if (!tokenQuery.isEmpty()) {
                match = caseSensitive ? tk.token.equals(tokenQuery) : tk.token.equalsIgnoreCase(tokenQuery);
            }

            if (!lemmaQuery.isEmpty()) {
                match = match && tk.lemma.equalsIgnoreCase(lemmaQuery);
            }

            if (!posQuery.equals("Null")) {
                match = match && tk.pos.equalsIgnoreCase(posQuery);
            }

            if (match) {
                int start = Math.max(0, i - left);
                int end = Math.min(tokens.size(), i + right + 1);
                return tokens.subList(start, end);
            }
        }

        return new ArrayList<>();
    }
    private static class SearchCondition {
        String word, lemma, pos;
        int left, right;
        boolean caseSensitive;

        public SearchCondition(String word, String lemma, String pos, int left, int right,boolean caseSensitive) {
            this.word = word;
            this.lemma = lemma;
            this.pos = pos;
            this.left = left;
            this.right = right;
            this.caseSensitive = caseSensitive;
        }

        @Override
        public String toString() {
            StringBuilder sb = new StringBuilder("Word: ").append(word);
            if (!lemma.isEmpty()) sb.append(" | Lemma: ").append(lemma);
            if (!pos.equals("Null")) sb.append(" | POS: ").append(pos);
            sb.append(" | Left: ").append(left).append(" | Right: ").append(right);
            sb.append(caseSensitive ?"| Case: On" : "| Case: Off");
            return sb.toString();
        }
    }
}
