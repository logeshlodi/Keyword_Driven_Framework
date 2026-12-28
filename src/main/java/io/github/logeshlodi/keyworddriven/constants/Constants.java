package io.github.logeshlodi.keyworddriven.constants;

import java.nio.file.Path;
import java.util.List;

/**
 * Fixed values shared by the framework.
 *
 * <p>Why a final class with a private constructor: constants are not meant to be
 * instantiated or extended. Column numbers are zero-based, the way Apache POI counts them.
 */
public final class Constants {

    private Constants() {
    }

    /** Built with {@link Path#of} so the same value works on Windows, macOS and Linux. */
    public static final Path DEFAULT_WORKBOOK = Path.of("src", "test", "resources", "test-data-core.xlsx");
    /** Lists every test case, the sheet that holds its steps, Run (Y/N) and tags. */
    public static final String TEST_CASES_SHEET = "TestCases";
    /** Local practice site steps; runs offline. */
    public static final String PRACTICE_SHEET = "PracticeHRM";
    /** OrangeHRM 5 public demo steps; needs the internet. */
    public static final String LIVE_SHEET = "OrangeHRM";
    /**
     * Demo Web Shop (Tricentis) public demo steps; needs the internet. Added in Dec 2026 for the
     * live twin of PRAC_03, because OrangeHRM 5 has no native {@code <select>} left to practise on.
     */
    public static final String DEMO_SHOP_SHEET = "DemoWebShop";
    /**
     * Steps for every common control on public practice sites (the-internet, Selenium's test pages,
     * jQuery UI demos, Test Pages, Expand Testing): cases CTRL_01 to CTRL_16, tag "controls". Added in
     * Dec 2026 with the keywords they use; needs the internet, so they are also tagged "live".
     */
    public static final String CONTROLS_SHEET = "Controls";
    /** Every sheet whose rows the runner executes (Legacy_v1 is history only). */
    public static final List<String> RUNNABLE_SHEETS = List.of(PRACTICE_SHEET, LIVE_SHEET, DEMO_SHOP_SHEET, CONTROLS_SHEET);
    /** The first layout (no Locator column), kept to show how the framework grew. */
    public static final String LEGACY_SHEET = "Legacy_v1";
    /** Documents each keyword; the Action Keyword dropdowns read their list from here. */
    public static final String KEYWORDS_SHEET = "Keywords";

    // Columns of a steps sheet (A = 0).
    public static final int TEST_CASE_ID_COLUMN = 0;
    public static final int TEST_CASE_NAME_COLUMN = 1;
    public static final int STEP_DESCRIPTION_COLUMN = 2;
    public static final int LOCATOR_COLUMN = 3;
    public static final int KEYWORD_COLUMN = LOCATOR_COLUMN + 1;
    public static final int DATA_COLUMN = LOCATOR_COLUMN + 2;

    /** Written in the Locator or Test Data column when a step does not need it. */
    public static final String NOT_APPLICABLE = "NA";

    // Locator types accepted in the Locator column, written as type=value (for example id=username).
    public static final String ID = "id";
    public static final String NAME = "name";
    public static final String XPATH = "xpath";
    public static final String LINK_TEXT = "linkText";
    public static final String PARTIAL_LINK_TEXT = "partialLinkText";
    public static final String TAGNAME = "tagName";
    public static final String CLASS_NAME = "className";
    public static final String CSS_SELECTOR = "cssSelector";

    /** Short aliases that read well in a spreadsheet; each maps to one of the types above. */
    public static final String CLASS_ALIAS = "class";
    public static final String CSS_ALIAS = "css";
    public static final String LINK_ALIAS = "link";
    public static final String TAG_ALIAS = "tag";

    public static final List<String> SUPPORTED_LOCATOR_TYPES = List.of(
            ID, NAME, XPATH, CSS_SELECTOR, CSS_ALIAS, CLASS_NAME, CLASS_ALIAS,
            LINK_TEXT, LINK_ALIAS, PARTIAL_LINK_TEXT, TAGNAME, TAG_ALIAS);
}
