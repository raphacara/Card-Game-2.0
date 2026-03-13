import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.image.BufferedImage;
import java.util.Locale;

@SuppressWarnings("serial")
public final class Window extends JFrame {

    private static final String MENU_SCREEN = "menu";
    private static final String GAME_SCREEN = "game";

    private static final Dimension SLOT_SIZE = new Dimension(92, 134);
    private static final Dimension CURRENT_CARD_SIZE = new Dimension(184, 250);
    private static final Dimension DRAW_PILE_SIZE = new Dimension(88, 126);

    private final ImageRepository images = new ImageRepository();
    private final CardLayout screenLayout = new CardLayout();
    private final JPanel screenPanel = new JPanel(screenLayout);

    private GameEngine engine = GameEngine.newShuffledGame();
    private AppLanguage language = AppLanguage.fromLocale(Locale.getDefault());
    private boolean hardMode;
    private boolean syncingControls;

    private final CardView[] slotViews = new CardView[GameEngine.SLOT_COUNT];
    private final CardView[] pileViews = new CardView[GameEngine.PILE_COUNT];
    private final JLabel[] rowLabels = new JLabel[GameEngine.ROWS];
    private final JLabel[] headerLabels = new JLabel[GameEngine.COLUMNS];

    private final JLabel menuEyebrowLabel = new JLabel();
    private final JLabel menuTitleLabel = new JLabel();
    private final JLabel menuSubtitleLabel = new JLabel();
    private final JTextArea menuDescriptionArea = createReadOnlyTextArea(15f, new Color(230, 236, 244));
    private final JLabel menuDeckChip = createChipLabel();
    private final JLabel menuPilesChip = createChipLabel();
    private final JLabel menuFinalChip = createChipLabel();
    private final ActionButton startButton = new ActionButton("", ActionButton.Style.PRIMARY);
    private final ToggleChip menuHardModeToggle = new ToggleChip();
    private final JComboBox<AppLanguage> menuLanguageCombo = new JComboBox<>(AppLanguage.values());

    private final JLabel titleLabel = new JLabel();
    private final JLabel subtitleLabel = new JLabel();
    private final JLabel boardTitleLabel = new JLabel();
    private final JLabel currentCardTitleLabel = new JLabel();
    private final JLabel currentCardMetaLabel = new JLabel();
    private final JLabel drawPilesTitleLabel = new JLabel();
    private final JLabel languageLabel = new JLabel();
    private final JLabel progressLabel = new JLabel();
    private final JLabel headerStatusLabel = new JLabel();
    private final JLabel stageChip = createChipLabel();
    private final JLabel scoreChip = createChipLabel();

    private final JTextArea statusArea = createReadOnlyTextArea(13f, new Color(214, 222, 232));

    private final ActionButton homeButton = new ActionButton("", ActionButton.Style.GHOST);
    private final ActionButton restartButton = new ActionButton("", ActionButton.Style.PRIMARY);
    private final ToggleChip hardModeToggle = new ToggleChip();
    private final JComboBox<AppLanguage> languageCombo = new JComboBox<>(AppLanguage.values());

    private final CardView currentCardView = new CardView(CURRENT_CARD_SIZE);
    private SurfacePanel headerSurface;
    private SurfacePanel menuHeroPanel;
    private SurfacePanel boardSurface;
    private JPanel sidebarPanel;
    private JPanel headerInfoPanel;
    private JPanel headerActionsPanel;
    private final JPanel boardHeaderSpacer = transparentPanel();

    public Window() {
        super("Patience Grid");
        configureFrame();
        buildInterface();
        bindControls();
        bindResponsiveBehavior();
        showMenuScreen();
        refreshUi();
        setVisible(true);
    }

    private void configureFrame() {
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(1120, 760));
        setSize(1400, 860);
        setLocationRelativeTo(null);
    }

    private void buildInterface() {
        screenPanel.setOpaque(false);
        screenPanel.add(buildMenuScreen(), MENU_SCREEN);
        screenPanel.add(buildGameScreen(), GAME_SCREEN);
        setContentPane(screenPanel);
    }

    private JComponent buildMenuScreen() {
        GradientPanel menuScreen = new GradientPanel(new GridBagLayout(), images.backgroundImage());
        menuScreen.setBorder(new EmptyBorder(12, 12, 12, 12));

        menuHeroPanel = new SurfacePanel(new BorderLayout(18, 18));
        menuHeroPanel.setPreferredSize(new Dimension(700, 520));
        menuHeroPanel.setBorder(new EmptyBorder(16, 18, 16, 18));

        JPanel content = transparentPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        menuEyebrowLabel.setFont(new Font("Dialog", Font.BOLD, 14));
        menuEyebrowLabel.setForeground(new Color(249, 191, 89));
        menuEyebrowLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        menuEyebrowLabel.setHorizontalAlignment(SwingConstants.CENTER);

        menuTitleLabel.setFont(new Font("Dialog", Font.BOLD, 54));
        menuTitleLabel.setForeground(Color.WHITE);
        menuTitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        menuTitleLabel.setHorizontalAlignment(SwingConstants.CENTER);

        menuSubtitleLabel.setFont(new Font("Dialog", Font.PLAIN, 17));
        menuSubtitleLabel.setForeground(new Color(220, 228, 236));
        menuSubtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        menuSubtitleLabel.setHorizontalAlignment(SwingConstants.CENTER);

        menuDescriptionArea.setAlignmentX(Component.CENTER_ALIGNMENT);
        menuDescriptionArea.setMaximumSize(new Dimension(620, 120));

        JPanel chipRow = transparentPanel();
        chipRow.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 0));
        chipRow.setAlignmentX(Component.CENTER_ALIGNMENT);
        chipRow.add(menuDeckChip);
        chipRow.add(menuPilesChip);
        chipRow.add(menuFinalChip);

        JPanel settingsRow = transparentPanel();
        settingsRow.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 0));
        settingsRow.setAlignmentX(Component.CENTER_ALIGNMENT);
        styleComboBox(menuLanguageCombo);
        settingsRow.add(menuHardModeToggle);
        settingsRow.add(menuLanguageCombo);

        startButton.setFont(new Font("Dialog", Font.BOLD, 17));
        startButton.setPreferredSize(new Dimension(240, 54));
        startButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        startButton.addActionListener(event -> startNewGame(true));

        content.add(menuEyebrowLabel);
        content.add(Box.createVerticalStrut(12));
        content.add(menuTitleLabel);
        content.add(Box.createVerticalStrut(8));
        content.add(menuSubtitleLabel);
        content.add(Box.createVerticalStrut(18));
        content.add(chipRow);
        content.add(Box.createVerticalStrut(16));
        content.add(menuDescriptionArea);
        content.add(Box.createVerticalGlue());
        content.add(settingsRow);
        content.add(Box.createVerticalStrut(14));
        content.add(startButton);

        menuHeroPanel.add(content, BorderLayout.CENTER);
        menuScreen.add(menuHeroPanel);
        return menuScreen;
    }

    private JComponent buildGameScreen() {
        GradientPanel gameScreen = new GradientPanel(new BorderLayout(10, 10), images.backgroundImage());
        gameScreen.setBorder(new EmptyBorder(8, 8, 8, 8));
        gameScreen.add(buildHeader(), BorderLayout.NORTH);
        gameScreen.add(buildContent(), BorderLayout.CENTER);
        return gameScreen;
    }

    private JComponent buildHeader() {
        headerSurface = new SurfacePanel(new GridBagLayout());
        headerSurface.setBorder(new EmptyBorder(10, 12, 10, 12));

        headerInfoPanel = transparentPanel();
        headerInfoPanel.setLayout(new BoxLayout(headerInfoPanel, BoxLayout.Y_AXIS));

        JPanel infoChipRow = transparentPanel();
        infoChipRow.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 0));
        infoChipRow.add(stageChip);
        infoChipRow.add(scoreChip);

        headerInfoPanel.add(infoChipRow);

        JPanel titleBox = transparentPanel();
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));

        titleLabel.setFont(new Font("Dialog", Font.BOLD, 28));
        titleLabel.setForeground(new Color(247, 243, 235));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);

        subtitleLabel.setFont(new Font("Dialog", Font.PLAIN, 13));
        subtitleLabel.setForeground(new Color(205, 214, 224));
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        subtitleLabel.setHorizontalAlignment(SwingConstants.CENTER);

        titleBox.add(Box.createVerticalGlue());
        titleBox.add(titleLabel);
        titleBox.add(Box.createVerticalStrut(6));
        titleBox.add(subtitleLabel);
        titleBox.add(Box.createVerticalGlue());

        headerActionsPanel = transparentPanel();
        headerActionsPanel.setLayout(new BoxLayout(headerActionsPanel, BoxLayout.Y_AXIS));

        headerStatusLabel.setFont(new Font("Dialog", Font.PLAIN, 13));
        headerStatusLabel.setForeground(new Color(214, 222, 232));
        headerStatusLabel.setAlignmentX(Component.RIGHT_ALIGNMENT);
        headerStatusLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        headerStatusLabel.setVisible(false);

        JPanel actionsRow = transparentPanel();
        actionsRow.setLayout(new FlowLayout(FlowLayout.RIGHT, 8, 0));

        homeButton.addActionListener(event -> showMenuScreen());
        restartButton.addActionListener(event -> startNewGame(false));

        hardModeToggle.addActionListener(event -> syncHardModeFrom(hardModeToggle));

        styleComboBox(languageCombo);
        languageLabel.setForeground(new Color(226, 232, 240));
        languageLabel.setFont(new Font("Dialog", Font.BOLD, 13));

        actionsRow.add(homeButton);
        actionsRow.add(restartButton);

        JPanel settingsRow = transparentPanel();
        settingsRow.setLayout(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        settingsRow.add(hardModeToggle);
        settingsRow.add(languageLabel);
        settingsRow.add(languageCombo);

        headerActionsPanel.add(actionsRow);
        headerActionsPanel.add(Box.createVerticalStrut(4));
        headerActionsPanel.add(settingsRow);

        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridy = 0;
        constraints.insets = new Insets(0, 0, 0, 0);
        constraints.fill = GridBagConstraints.HORIZONTAL;

        constraints.gridx = 0;
        constraints.weightx = 1;
        constraints.anchor = GridBagConstraints.WEST;
        headerSurface.add(headerInfoPanel, constraints);

        constraints.gridx = 1;
        constraints.weightx = 0;
        constraints.fill = GridBagConstraints.NONE;
        constraints.anchor = GridBagConstraints.CENTER;
        headerSurface.add(titleBox, constraints);

        constraints.gridx = 2;
        constraints.weightx = 1;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.anchor = GridBagConstraints.EAST;
        headerSurface.add(headerActionsPanel, constraints);
        return headerSurface;
    }

    private JComponent buildContent() {
        JPanel content = transparentPanel();
        content.setLayout(new BorderLayout(10, 0));
        content.add(buildBoardSection(), BorderLayout.CENTER);
        content.add(buildSidebar(), BorderLayout.EAST);
        return content;
    }

    private JComponent buildBoardSection() {
        boardSurface = new SurfacePanel(new BorderLayout(10, 10));
        boardSurface.setBorder(new EmptyBorder(8, 12, 10, 12));
        boardSurface.setPreferredSize(new Dimension(920, 660));

        boardTitleLabel.setFont(new Font("Dialog", Font.BOLD, 18));
        boardTitleLabel.setForeground(new Color(247, 243, 235));
        boardSurface.add(boardTitleLabel, BorderLayout.NORTH);

        JPanel boardGrid = transparentPanel();
        boardGrid.setLayout(new GridBagLayout());

        GridBagConstraints constraints = new GridBagConstraints();
        constraints.insets = new Insets(2, 2, 2, 2);
        constraints.fill = GridBagConstraints.NONE;

        constraints.gridx = 0;
        constraints.gridy = 0;
        boardGrid.add(boardHeaderSpacer, constraints);

        for (int column = 0; column < GameEngine.COLUMNS; column++) {
            JLabel headerLabel = createBoardHeader();
            headerLabels[column] = headerLabel;
            constraints.gridx = column + 1;
            constraints.gridy = 0;
            boardGrid.add(headerLabel, constraints);
        }

        for (int row = 0; row < GameEngine.ROWS; row++) {
            JLabel rowLabel = createRowLabel();
            rowLabels[row] = rowLabel;
            constraints.gridx = 0;
            constraints.gridy = row + 1;
            boardGrid.add(rowLabel, constraints);

            for (int column = 0; column < GameEngine.COLUMNS; column++) {
                final int slotIndex = (row * GameEngine.COLUMNS) + column;
                CardView cardView = new CardView(SLOT_SIZE);
                cardView.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent event) {
                        handleSlotClick(slotIndex);
                    }
                });

                slotViews[slotIndex] = cardView;
                constraints.gridx = column + 1;
                constraints.gridy = row + 1;
                boardGrid.add(cardView, constraints);
            }
        }

        boardSurface.add(boardGrid, BorderLayout.CENTER);
        return boardSurface;
    }

    private JComponent buildSidebar() {
        sidebarPanel = transparentPanel();
        sidebarPanel.setPreferredSize(new Dimension(260, 660));
        sidebarPanel.setLayout(new BoxLayout(sidebarPanel, BoxLayout.Y_AXIS));

        SurfacePanel controlSurface = new SurfacePanel(new BorderLayout(8, 10));
        controlSurface.setBorder(new EmptyBorder(8, 10, 10, 10));
        currentCardTitleLabel.setFont(new Font("Dialog", Font.BOLD, 15));
        currentCardTitleLabel.setForeground(Color.WHITE);
        currentCardMetaLabel.setFont(new Font("Dialog", Font.BOLD, 12));
        currentCardMetaLabel.setForeground(new Color(236, 221, 184));
        currentCardMetaLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel controlContent = transparentPanel();
        controlContent.setLayout(new BoxLayout(controlContent, BoxLayout.Y_AXIS));
        currentCardView.setAlignmentX(Component.CENTER_ALIGNMENT);
        currentCardMetaLabel.setHorizontalAlignment(SwingConstants.CENTER);
        statusArea.setAlignmentX(Component.CENTER_ALIGNMENT);

        controlContent.add(currentCardTitleLabel);
        controlContent.add(Box.createVerticalStrut(6));
        controlContent.add(currentCardView);
        controlContent.add(Box.createVerticalStrut(6));
        controlContent.add(currentCardMetaLabel);
        controlContent.add(Box.createVerticalStrut(8));
        controlContent.add(statusArea);

        controlSurface.add(controlContent, BorderLayout.CENTER);

        SurfacePanel drawSurface = new SurfacePanel(new BorderLayout(8, 10));
        drawSurface.setBorder(new EmptyBorder(8, 10, 10, 10));
        drawPilesTitleLabel.setFont(new Font("Dialog", Font.BOLD, 15));
        drawPilesTitleLabel.setForeground(Color.WHITE);
        drawSurface.add(drawPilesTitleLabel, BorderLayout.NORTH);

        JPanel piles = transparentPanel();
        piles.setLayout(new GridLayout(2, 2, 8, 8));
        for (int pileIndex = 0; pileIndex < GameEngine.PILE_COUNT; pileIndex++) {
            final int currentPile = pileIndex;
            CardView pileView = new CardView(DRAW_PILE_SIZE);
            pileView.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent event) {
                    handlePileClick(currentPile);
                }
            });
            pileViews[pileIndex] = pileView;
            piles.add(pileView);
        }
        drawSurface.add(piles, BorderLayout.CENTER);

        sidebarPanel.add(controlSurface);
        sidebarPanel.add(Box.createVerticalStrut(8));
        sidebarPanel.add(drawSurface);
        sidebarPanel.add(Box.createVerticalGlue());
        return sidebarPanel;
    }

    private void bindControls() {
        bindLanguageSelector(menuLanguageCombo);
        bindLanguageSelector(languageCombo);

        menuHardModeToggle.addActionListener(event -> syncHardModeFrom(menuHardModeToggle));
    }

    private void bindResponsiveBehavior() {
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent event) {
                SwingUtilities.invokeLater(() -> {
                    applyResponsiveLayout();
                    refreshUi();
                });
            }
        });
    }

    private void bindLanguageSelector(JComboBox<AppLanguage> comboBox) {
        comboBox.addActionListener(event -> {
            if (syncingControls) {
                return;
            }
            Object selected = comboBox.getSelectedItem();
            if (selected instanceof AppLanguage) {
                language = (AppLanguage) selected;
                refreshUi();
            }
        });
    }

    private void syncHardModeFrom(AbstractButton source) {
        if (syncingControls) {
            return;
        }
        hardMode = source.isSelected();
        refreshUi();
    }

    private void startNewGame(boolean showGameAfterReset) {
        engine = GameEngine.newShuffledGame();
        if (showGameAfterReset) {
            showGameScreen();
        }
        refreshUi();
    }

    private void showMenuScreen() {
        screenLayout.show(screenPanel, MENU_SCREEN);
    }

    private void showGameScreen() {
        screenLayout.show(screenPanel, GAME_SCREEN);
    }

    private void handlePileClick(int pileIndex) {
        if (!engine.canDrawFromPile(pileIndex)) {
            return;
        }
        engine.drawFromPile(pileIndex);
        refreshUi();
    }

    private void handleSlotClick(int slotIndex) {
        if (engine.canPlaceAt(slotIndex)) {
            engine.placeCurrentCard(slotIndex);
            refreshUi();
            return;
        }
        if (engine.canRevealFinalSlot(slotIndex)) {
            engine.revealFinalSlot(slotIndex);
            refreshUi();
        }
    }

    private void refreshUi() {
        applyResponsiveLayout();
        setTitle(AppStrings.windowTitle(language));
        syncControls();
        refreshMenu();
        refreshGame();
        repaint();
    }

    private void syncControls() {
        syncingControls = true;
        try {
            menuLanguageCombo.setSelectedItem(language);
            languageCombo.setSelectedItem(language);
            menuHardModeToggle.setSelected(hardMode);
            hardModeToggle.setSelected(hardMode);
        } finally {
            syncingControls = false;
        }
    }

    private void refreshMenu() {
        menuEyebrowLabel.setText(AppStrings.menuEyebrow(language));
        menuTitleLabel.setText(AppStrings.title(language));
        menuSubtitleLabel.setText(fitSingleLine(AppStrings.subtitle(language), menuSubtitleLabel.getFont(), Math.max(320, getWidth() / 2)));
        menuDescriptionArea.setText(AppStrings.menuDescription(language));
        startButton.setText(AppStrings.menuStart(language));
        menuHardModeToggle.setText(AppStrings.hardMode(language));
        menuDeckChip.setText(AppStrings.menuDeckChip(language));
        menuPilesChip.setText(AppStrings.menuPilesChip(language));
        menuFinalChip.setText(AppStrings.menuFinalChip(language));
        applyChip(menuDeckChip, menuDeckChip.getText(), new Color(255, 255, 255, 34), Color.WHITE);
        applyChip(menuPilesChip, menuPilesChip.getText(), new Color(255, 255, 255, 34), Color.WHITE);
        applyChip(menuFinalChip, menuFinalChip.getText(), new Color(249, 191, 89, 88), new Color(18, 29, 36));
    }

    private void refreshGame() {
        titleLabel.setText(AppStrings.title(language));
        subtitleLabel.setText(fitSingleLine(AppStrings.subtitle(language), subtitleLabel.getFont(), Math.max(260, getWidth() / 3)));
        boardTitleLabel.setText(AppStrings.boardTitle(language));
        currentCardTitleLabel.setText(AppStrings.currentCardTitle(language));
        drawPilesTitleLabel.setText(AppStrings.drawPilesTitle(language));
        headerStatusLabel.setText(fitSingleLine(headerStatusText(), headerStatusLabel.getFont(), Math.max(260, getWidth() / 4)));
        statusArea.setText(statusText());

        homeButton.setText(AppStrings.backToMenu(language));
        restartButton.setText(AppStrings.restart(language));
        hardModeToggle.setText(AppStrings.hardMode(language));
        languageLabel.setText(AppStrings.languageLabel(language));

        applyChip(stageChip, AppStrings.stageLabel(language, engine.getPhase()), phaseColor(engine.getPhase()), Color.WHITE);
        applyChip(scoreChip, AppStrings.scoreBadge(language, engine), scoreChipColor(), scoreChipTextColor());

        String[] headers = AppStrings.columnHeaders();
        for (int column = 0; column < headerLabels.length; column++) {
            headerLabels[column].setText(headers[column]);
        }
        for (int row = 0; row < rowLabels.length; row++) {
            Card.Suit suit = Card.Suit.values()[row];
            rowLabels[row].setText(suit.displayName(language));
            rowLabels[row].setForeground(suitColor(suit));
        }

        for (int slotIndex = 0; slotIndex < slotViews.length; slotIndex++) {
            refreshSlot(slotIndex);
        }
        for (int pileIndex = 0; pileIndex < pileViews.length; pileIndex++) {
            refreshPile(pileIndex);
        }
        refreshCurrentCard();
    }

    private void refreshSlot(int slotIndex) {
        CardView slotView = slotViews[slotIndex];
        Card visibleCard = engine.getVisibleCardAt(slotIndex);
        boolean placementMove = engine.canPlaceAt(slotIndex);
        boolean finalRevealMove = engine.canRevealFinalSlot(slotIndex);
        boolean interactive = placementMove || finalRevealMove;
        boolean highlight = finalRevealMove || (placementMove && !hardMode);
        Boolean correctness = slotCorrectness(slotIndex, visibleCard);

        if (visibleCard != null) {
            String bottomText = visibleCard.displayName(language);
            if (engine.isFinalRevealed(slotIndex) && Boolean.TRUE.equals(correctness)) {
                bottomText = AppStrings.correctReveal(language);
            } else if (Boolean.FALSE.equals(correctness)) {
                bottomText = AppStrings.wrongReveal(language);
            }

            slotView.configure(
                    images.cardFace(visibleCard),
                    visibleCard.shortLabel(),
                    "",
                    bottomText,
                    highlight,
                    interactive,
                    false,
                    correctness
            );
            slotView.setToolTipText(visibleCard.displayName(language));
            return;
        }

        if (engine.isAceSlot(slotIndex)) {
            slotView.configure(
                    null,
                    AppStrings.aceAnchor(language),
                    "",
                    "",
                    false,
                    false,
                    false,
                    null
            );
            slotView.setToolTipText(null);
            return;
        }

        String bottomText = "";
        if (finalRevealMove) {
            bottomText = AppStrings.revealHere(language);
        } else if (placementMove && !hardMode) {
            bottomText = AppStrings.placeHere(language);
        }

        slotView.configure(
                images.cardBack(finalRevealMove),
                "",
                "",
                bottomText,
                highlight,
                interactive,
                false,
                null
        );
        slotView.setToolTipText(interactive ? bottomText : null);
    }

    private void refreshPile(int pileIndex) {
        GameEngine.PileState pileState = engine.getPileState(pileIndex);
        boolean interactive = engine.canDrawFromPile(pileIndex);
        boolean highlight = interactive;
        boolean dimmed = pileState != GameEngine.PileState.AVAILABLE;
        Boolean correctness = pileState == GameEngine.PileState.COMPLETE ? Boolean.TRUE : null;

        pileViews[pileIndex].configure(
                images.cardBack(interactive),
                AppStrings.pileLabel(language, pileIndex + 1),
                "",
                AppStrings.pileStatus(language, pileState),
                highlight,
                interactive,
                dimmed,
                correctness
        );
        pileViews[pileIndex].setToolTipText(AppStrings.pileStatus(language, pileState));
    }

    private void refreshCurrentCard() {
        if (engine.getCurrentCard() != null) {
            Card currentCard = engine.getCurrentCard();
            currentCardMetaLabel.setText(AppStrings.currentCardWaiting(language));
            currentCardView.configure(
                    images.cardFace(currentCard),
                    "",
                    "",
                    fitSingleLine(currentCard.displayName(language), currentCardView.getFont(), currentCardView.getPreferredSize().width - 24),
                    false,
                    false,
                    false,
                    null
            );
            currentCardView.setToolTipText(currentCard.displayName(language));
            return;
        }

        if (engine.getPhase() == GameEngine.Phase.FINAL_REVEAL) {
            currentCardMetaLabel.setText("");
            currentCardView.configure(
                    null,
                    AppStrings.currentCardReview(language),
                    String.valueOf(engine.getPendingFinalRevealCount()),
                    AppStrings.finalRevealStatus(
                            language,
                            engine.getPendingFinalRevealCount(),
                            engine.getCorrectFinalRevealCount(),
                            engine.getIncorrectFinalRevealCount()
                    ),
                    false,
                    false,
                    false,
                    null
            );
            currentCardView.setToolTipText(null);
            return;
        }

        if (engine.getPhase() == GameEngine.Phase.FINISHED) {
            boolean won = engine.getOutcome() == GameEngine.Outcome.WON;
            currentCardMetaLabel.setText("");
            currentCardView.configure(
                    null,
                    won ? AppStrings.won(language) : AppStrings.lost(language),
                    "",
                    AppStrings.finishedDetail(language, won, engine.getCorrectFinalRevealCount(), engine.getIncorrectFinalRevealCount()),
                    false,
                    false,
                    false,
                    won
            );
            currentCardView.setToolTipText(null);
            return;
        }

        int pileNumber = engine.getActivePileIndex() + 1;
        currentCardMetaLabel.setText(AppStrings.currentCardWaiting(language));
        currentCardView.configure(
                images.cardBack(true),
                "",
                "",
                AppStrings.pileLabel(language, pileNumber),
                false,
                false,
                false,
                null
        );
        currentCardView.setToolTipText(null);
    }

    private String progressText() {
        if (engine.getPhase() == GameEngine.Phase.FINAL_REVEAL || engine.getPhase() == GameEngine.Phase.FINISHED) {
            return AppStrings.finalRevealStatus(
                    language,
                    engine.getPendingFinalRevealCount(),
                    engine.getCorrectFinalRevealCount(),
                    engine.getIncorrectFinalRevealCount()
            );
        }
        return AppStrings.progress(language, engine.getPlacedCount(), engine.getUnresolvedCount());
    }

    private String headerStatusText() {
        return "";
    }

    private String statusText() {
        if (engine.getPhase() == GameEngine.Phase.FINISHED) {
            boolean won = engine.getOutcome() == GameEngine.Outcome.WON;
            return (won ? AppStrings.won(language) : AppStrings.lost(language))
                    + "\n"
                    + AppStrings.finishedDetail(language, won, engine.getCorrectFinalRevealCount(), engine.getIncorrectFinalRevealCount());
        }

        if (engine.getPhase() == GameEngine.Phase.FINAL_REVEAL) {
            return AppStrings.finalRevealStatus(
                    language,
                    engine.getPendingFinalRevealCount(),
                    engine.getCorrectFinalRevealCount(),
                    engine.getIncorrectFinalRevealCount()
            );
        }

        if (engine.getCurrentCard() == null) {
            return AppStrings.waitingToDraw(language, engine.getActivePileIndex() + 1);
        }

        return AppStrings.placeCard(language, engine.getCurrentCard(), slotLabel(engine.getExpectedSlot()));
    }

    private String slotLabel(int slotIndex) {
        Card.Suit suit = Card.Suit.values()[slotIndex / GameEngine.COLUMNS];
        Card.Rank rank = Card.Rank.values()[slotIndex % GameEngine.COLUMNS];
        return suit.displayName(language) + " " + rank.shortLabel();
    }

    private Boolean slotCorrectness(int slotIndex, Card visibleCard) {
        if (visibleCard == null) {
            return null;
        }
        if (engine.isCardCorrectAt(slotIndex)) {
            return Boolean.TRUE;
        }
        if (engine.getPhase() == GameEngine.Phase.FINISHED) {
            return Boolean.FALSE;
        }
        return null;
    }

    private static JPanel transparentPanel() {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        return panel;
    }

    private void applyResponsiveLayout() {
        int windowWidth = Math.max(getWidth(), 1120);
        int windowHeight = Math.max(getHeight(), 760);

        int heroWidth = clamp((int) (windowWidth * 0.5), 620, 840);
        int heroHeight = clamp((int) (windowHeight * 0.58), 460, 590);
        if (menuHeroPanel != null) {
            menuHeroPanel.setPreferredSize(new Dimension(heroWidth, heroHeight));
        }

        int sidebarWidth = clamp((int) (windowWidth * 0.17), 206, 274);
        int rowLabelWidth = clamp((int) (windowWidth * 0.068), 76, 104);
        int slotWidth = clamp((windowWidth - sidebarWidth - rowLabelWidth - 124) / 8, 74, 112);
        int slotHeight = (int) Math.round(slotWidth * 1.44);
        int pileWidth = clamp((sidebarWidth - 34) / 2, 78, 116);
        int pileHeight = (int) Math.round(pileWidth * 1.42);
        int currentWidth = clamp(sidebarWidth - 70, 108, 144);
        int currentHeight = (int) Math.round(currentWidth * 1.32);
        int headerSideWidth = clamp((windowWidth - 340) / 3, 232, 392);

        menuTitleLabel.setFont(new Font("Dialog", Font.BOLD, clamp(windowWidth / 28, 42, 54)));
        menuEyebrowLabel.setFont(new Font("Dialog", Font.BOLD, clamp(windowWidth / 95, 14, 18)));
        menuSubtitleLabel.setFont(new Font("Dialog", Font.PLAIN, clamp(windowWidth / 82, 16, 21)));
        menuDescriptionArea.setFont(new Font("Dialog", Font.PLAIN, clamp(windowWidth / 96, 13, 16)));

        titleLabel.setFont(new Font("Dialog", Font.BOLD, clamp(windowWidth / 58, 24, 34)));
        subtitleLabel.setFont(new Font("Dialog", Font.PLAIN, clamp(windowWidth / 108, 12, 15)));
        boardTitleLabel.setFont(new Font("Dialog", Font.BOLD, clamp(windowWidth / 86, 17, 20)));
        currentCardTitleLabel.setFont(new Font("Dialog", Font.BOLD, clamp(windowWidth / 112, 14, 17)));
        currentCardMetaLabel.setFont(new Font("Dialog", Font.BOLD, clamp(windowWidth / 132, 11, 13)));
        drawPilesTitleLabel.setFont(new Font("Dialog", Font.BOLD, clamp(windowWidth / 112, 14, 17)));
        headerStatusLabel.setFont(new Font("Dialog", Font.PLAIN, clamp(windowWidth / 126, 11, 13)));
        statusArea.setFont(new Font("Dialog", Font.PLAIN, clamp(windowWidth / 124, 11, 13)));
        homeButton.setFont(new Font("Dialog", Font.BOLD, clamp(windowWidth / 122, 11, 13)));
        restartButton.setFont(new Font("Dialog", Font.BOLD, clamp(windowWidth / 116, 12, 14)));
        hardModeToggle.setFont(new Font("Dialog", Font.BOLD, clamp(windowWidth / 124, 11, 13)));
        menuHardModeToggle.setFont(new Font("Dialog", Font.BOLD, clamp(windowWidth / 112, 12, 14)));

        for (JLabel rowLabel : rowLabels) {
            if (rowLabel != null) {
                rowLabel.setPreferredSize(new Dimension(rowLabelWidth, slotHeight));
                rowLabel.setMinimumSize(new Dimension(rowLabelWidth, slotHeight));
                rowLabel.setFont(new Font("Dialog", Font.BOLD, clamp(slotWidth / 5, 13, 16)));
            }
        }
        for (JLabel headerLabel : headerLabels) {
            if (headerLabel != null) {
                headerLabel.setPreferredSize(new Dimension(slotWidth, 24));
                headerLabel.setMinimumSize(new Dimension(slotWidth, 24));
                headerLabel.setFont(new Font("Dialog", Font.BOLD, clamp(slotWidth / 5, 13, 17)));
            }
        }
        boardHeaderSpacer.setPreferredSize(new Dimension(rowLabelWidth, 24));
        boardHeaderSpacer.setMinimumSize(new Dimension(rowLabelWidth, 24));
        for (CardView slotView : slotViews) {
            if (slotView != null) {
                slotView.setCardSize(new Dimension(slotWidth, slotHeight));
            }
        }
        for (CardView pileView : pileViews) {
            if (pileView != null) {
                pileView.setCardSize(new Dimension(pileWidth, pileHeight));
            }
        }
        currentCardView.setCardSize(new Dimension(currentWidth, currentHeight));

        if (sidebarPanel != null) {
            sidebarPanel.setPreferredSize(new Dimension(sidebarWidth, Math.max(500, windowHeight - 126)));
        }
        if (boardSurface != null) {
            boardSurface.setPreferredSize(new Dimension(windowWidth - sidebarWidth - 52, Math.max(500, windowHeight - 126)));
        }
        if (headerInfoPanel != null) {
            Dimension sideDimension = new Dimension(headerSideWidth, 88);
            headerInfoPanel.setPreferredSize(sideDimension);
            headerInfoPanel.setMinimumSize(sideDimension);
        }
        if (headerActionsPanel != null) {
            Dimension sideDimension = new Dimension(headerSideWidth, 88);
            headerActionsPanel.setPreferredSize(sideDimension);
            headerActionsPanel.setMinimumSize(sideDimension);
        }

        Dimension topControlSize = new Dimension(clamp(windowWidth / 15, 88, 108), 34);
        homeButton.setPreferredSize(topControlSize);
        restartButton.setPreferredSize(new Dimension(clamp(windowWidth / 11, 128, 168), 34));
        hardModeToggle.setPreferredSize(new Dimension(clamp(windowWidth / 10, 142, 172), 34));
        menuHardModeToggle.setPreferredSize(new Dimension(clamp(windowWidth / 9, 170, 230), 44));
        startButton.setPreferredSize(new Dimension(clamp(windowWidth / 6, 230, 300), 54));
        languageCombo.setPreferredSize(new Dimension(clamp(windowWidth / 13, 128, 154), 34));
        languageCombo.setMinimumSize(languageCombo.getPreferredSize());
        menuLanguageCombo.setPreferredSize(new Dimension(clamp(windowWidth / 8, 164, 204), 40));
        menuLanguageCombo.setMinimumSize(menuLanguageCombo.getPreferredSize());

        if (statusArea.getParent() != null) {
            int textWidth = sidebarWidth - 20;
            statusArea.setMaximumSize(new Dimension(textWidth, 104));
            statusArea.setPreferredSize(new Dimension(textWidth, 88));
        }
        if (headerStatusLabel.getParent() != null) {
            headerStatusLabel.setMaximumSize(new Dimension(headerSideWidth, 24));
        }

        styleComboBox(menuLanguageCombo);
        styleComboBox(languageCombo);
        revalidate();
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private String fitSingleLine(String text, Font font, int maxWidth) {
        FontMetrics metrics = getFontMetrics(font);
        if (metrics.stringWidth(text) <= maxWidth) {
            return text;
        }
        String ellipsis = "...";
        int end = text.length();
        while (end > 1 && metrics.stringWidth(text.substring(0, end) + ellipsis) > maxWidth) {
            end--;
        }
        return text.substring(0, Math.max(1, end)) + ellipsis;
    }

    private static JTextArea createReadOnlyTextArea(float size, Color foreground) {
        JTextArea area = new JTextArea();
        area.setOpaque(false);
        area.setEditable(false);
        area.setFocusable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setForeground(foreground);
        area.setFont(new Font("Dialog", Font.PLAIN, Math.round(size)));
        area.setBorder(null);
        return area;
    }

    private static JLabel createBoardHeader() {
        JLabel label = new JLabel("", SwingConstants.CENTER);
        label.setPreferredSize(new Dimension(SLOT_SIZE.width, 24));
        label.setFont(new Font("Dialog", Font.BOLD, 13));
        label.setForeground(new Color(245, 224, 181));
        label.setOpaque(true);
        label.setBackground(new Color(210, 156, 58, 14));
        label.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(246, 198, 96, 42), 1, true),
                new EmptyBorder(3, 8, 3, 8)
        ));
        return label;
    }

    private static JLabel createRowLabel() {
        JLabel label = new JLabel("", SwingConstants.LEFT);
        label.setPreferredSize(new Dimension(108, SLOT_SIZE.height));
        label.setFont(new Font("Dialog", Font.BOLD, 14));
        label.setBorder(new EmptyBorder(0, 4, 0, 4));
        return label;
    }

    private static JLabel createChipLabel() {
        JLabel label = new JLabel();
        label.setOpaque(true);
        label.setFont(new Font("Dialog", Font.BOLD, 11));
        label.setHorizontalAlignment(SwingConstants.CENTER);
        label.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(246, 198, 96, 52), 1, true),
                new EmptyBorder(5, 10, 5, 10)
        ));
        return label;
    }

    private static void applyChip(JLabel label, String text, Color background, Color foreground) {
        label.setText(text);
        label.setBackground(background);
        label.setForeground(foreground);
    }

    private static void styleComboBox(JComboBox<?> comboBox) {
        comboBox.setFont(new Font("Dialog", Font.BOLD, 12));
        comboBox.setBackground(new Color(240, 232, 214));
        comboBox.setForeground(new Color(32, 31, 25));
        comboBox.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(246, 198, 96, 96), 1, true),
                new EmptyBorder(3, 8, 3, 8)
        ));
        comboBox.setFocusable(false);

        comboBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                label.setFont(new Font("Dialog", Font.BOLD, 12));
                label.setBorder(new EmptyBorder(4, 8, 4, 8));
                if (isSelected) {
                    label.setBackground(new Color(234, 185, 79));
                    label.setForeground(new Color(27, 28, 22));
                } else {
                    label.setBackground(new Color(240, 232, 214));
                    label.setForeground(new Color(32, 31, 25));
                }
                return label;
            }
        });
    }

    private static Color suitColor(Card.Suit suit) {
        switch (suit) {
            case HEARTS:
                return new Color(228, 112, 100);
            case DIAMONDS:
                return new Color(232, 180, 72);
            case CLUBS:
                return new Color(117, 191, 148);
            case SPADES:
            default:
                return new Color(190, 198, 182);
        }
    }

    private static Color phaseColor(GameEngine.Phase phase) {
        switch (phase) {
            case READY_TO_PLACE:
                return new Color(72, 132, 182, 212);
            case FINAL_REVEAL:
                return new Color(219, 168, 72, 216);
            case FINISHED:
                return new Color(78, 152, 96, 216);
            case READY_TO_DRAW:
            default:
                return new Color(102, 104, 92, 206);
        }
    }

    private Color scoreChipColor() {
        if (engine.getPhase() == GameEngine.Phase.FINAL_REVEAL || engine.getPhase() == GameEngine.Phase.FINISHED) {
            return engine.getIncorrectFinalRevealCount() > 0
                    ? new Color(170, 76, 72, 206)
                    : new Color(78, 152, 96, 206);
        }
        return new Color(246, 198, 96, 20);
    }

    private Color scoreChipTextColor() {
        if (engine.getPhase() == GameEngine.Phase.FINAL_REVEAL || engine.getPhase() == GameEngine.Phase.FINISHED) {
            return Color.WHITE;
        }
        return new Color(243, 246, 249);
    }
}
