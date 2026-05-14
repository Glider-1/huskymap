import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.regex.MatchResult;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

// import the minpq data structure
import minpq.*;

/**
 * Display the most commonly-reported WCAG recommendations.
 */
public class ReportAnalyzer {
    public static void main(String[] args) throws IOException {

        // load wcag tags and definitions from data/wcag.tsv
        File wcagTags = new File("data/wcag.tsv");

        Map<String, String> wcagDefinitions = new LinkedHashMap<>();
        try (Scanner scanner = new Scanner(wcagTags)) {
            while (scanner.hasNextLine()) {

                // the tags in the report are in the form "wcag143"
                // format the wcag.tsv tags to match for eval
                String[] line = scanner.nextLine().split("\t", 2);
                String formattedTag = "wcag" + line[0].replace(".", ""); 
                wcagDefinitions.put(formattedTag, line[1]);
            }
        }

        Map<String, Long> wcagCounts = new LinkedHashMap<>();

        // use regex to find all wcag tags in reports of format "wcag---"
        Pattern re = Pattern.compile("wcag\\d{3,4}");

        // compile reports into list
        File reports = new File("data/reports/");
        File[] reportList = reports.listFiles();

        if (reportList != null) {

            // iterate through report list
            for (File report : reportList) {

                // read report as string and find all matches of wcag tags using regex
                String fileContent = Files.readString(report.toPath());
                Matcher matcher = re.matcher(fileContent);

                // eval when a tag is found
                while (matcher.find()) {
                    String tag = matcher.group();

                    // if tag is in wcagDefinitions and not in wcagCounts, add to wcagCounts with count 1
                    // if tag is in wcagDefinitions and in wcagCounts, increment the wcagCounts count
                    if (wcagDefinitions.containsKey(tag) && !wcagCounts.containsKey(tag)) {
                        wcagCounts.put(tag, 1L);
                    } else if (wcagDefinitions.containsKey(tag) && wcagCounts.containsKey(tag)) {
                        wcagCounts.put(tag, wcagCounts.get(tag) + 1);
                    }
                }
            }
        }

        MinPQ<String> topWcag = new DoubleMapMinPQ<>();

        // negate the counts to reverse priority order
        // this is how we turn a MaxPQ problem into a MinPQ problem
        for (String tag : wcagCounts.keySet()) {
            topWcag.add(tag, -1 * wcagCounts.get(tag));
        }

        // print most common wcag tags
        System.out.println("\nmost commonly-reported WCAG tags:\n");
        while (!topWcag.isEmpty()) {
            String tag = topWcag.removeMin();
            System.out.println(tag + " - count: " + wcagCounts.get(tag) + " | " + wcagDefinitions.get(tag));
        }
        System.out.println("---\n");

    }
}