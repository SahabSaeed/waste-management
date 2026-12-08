package com.wastemgmt.config;

import com.wastemgmt.model.WasteItem;
import com.wastemgmt.model.WasteType;
import com.wastemgmt.repository.WasteItemRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Inserts sample classification data on first start.
 * NOTE: the rates (PKR per kg) are illustrative sample values, not market prices.
 */
@Component
public class WasteItemSeeder implements CommandLineRunner {

    private static final String BLUE = "Blue bin (Plastic)";
    private static final String YELLOW = "Yellow bin (Paper)";
    private static final String WHITE = "White bin (Glass)";
    private static final String GREEN = "Green bin (Organic)";
    private static final String RED = "Red bin (E-waste)";
    private static final String GREY = "Grey bin (General waste)";

    private final WasteItemRepository wasteItemRepository;

    public WasteItemSeeder(WasteItemRepository wasteItemRepository) {
        this.wasteItemRepository = wasteItemRepository;
    }

    @Override
    public void run(String... args) {
        if (wasteItemRepository.count() > 0) {
            return;
        }

        wasteItemRepository.saveAll(List.of(
                // Plastic
                new WasteItem("Plastic bottle", WasteType.PLASTIC, BLUE, true, 70,
                        "Empty and rinse it, remove the cap, then crush it."),
                new WasteItem("Plastic bag", WasteType.PLASTIC, BLUE, true, 20,
                        "Keep bags clean and dry and bundle them together."),
                new WasteItem("Plastic container", WasteType.PLASTIC, BLUE, true, 50,
                        "Rinse off food before disposing."),
                new WasteItem("Shampoo bottle", WasteType.PLASTIC, BLUE, true, 60,
                        "Rinse it out and keep the cap on."),
                new WasteItem("Styrofoam cup", WasteType.PLASTIC, GREY, false, 0,
                        "Cannot be recycled locally. Prefer reusable cups."),

                // Paper
                new WasteItem("Newspaper", WasteType.PAPER, YELLOW, true, 35,
                        "Keep it dry. Wet paper cannot be recycled."),
                new WasteItem("Cardboard box", WasteType.PAPER, YELLOW, true, 30,
                        "Flatten the box before handing it over."),
                new WasteItem("Office paper", WasteType.PAPER, YELLOW, true, 45,
                        "Remove staples and plastic covers if possible."),
                new WasteItem("Used tissue", WasteType.PAPER, GREY, false, 0,
                        "Soiled tissue goes to general waste."),
                new WasteItem("Greasy pizza box", WasteType.PAPER, GREY, false, 0,
                        "Grease spoils recycled paper. Dispose with general waste."),

                // Glass
                new WasteItem("Glass bottle", WasteType.GLASS, WHITE, true, 15,
                        "Rinse it and remove the cap. Handle with care."),
                new WasteItem("Glass jar", WasteType.GLASS, WHITE, true, 10,
                        "Rinse it and remove the lid."),
                new WasteItem("Broken glass", WasteType.GLASS, WHITE, true, 5,
                        "Wrap it in thick paper and label it for the collector's safety."),

                // Organic
                new WasteItem("Vegetable peels", WasteType.ORGANIC, GREEN, true, 0,
                        "Can be composted or sent to a biogas unit."),
                new WasteItem("Fruit waste", WasteType.ORGANIC, GREEN, true, 0,
                        "Can be composted or sent to a biogas unit."),
                new WasteItem("Leftover food", WasteType.ORGANIC, GREEN, true, 0,
                        "Do not mix it with plastic or packaging."),
                new WasteItem("Tea leaves", WasteType.ORGANIC, GREEN, true, 0,
                        "Good for compost. Remove the tea bag if it has plastic."),
                new WasteItem("Eggshells", WasteType.ORGANIC, GREEN, true, 0,
                        "Crush them and add to compost."),
                new WasteItem("Garden leaves", WasteType.ORGANIC, GREEN, true, 0,
                        "Ideal for compost. Keep them free of plastic."),

                // E-waste
                new WasteItem("Old mobile phone", WasteType.E_WASTE, RED, true, 500,
                        "Remove personal data first and hand over to an e-waste collector."),
                new WasteItem("Battery (AA/AAA)", WasteType.E_WASTE, RED, true, 40,
                        "Never put batteries in normal bins."),
                new WasteItem("Charger or cable", WasteType.E_WASTE, RED, true, 150,
                        "Bundle cables together before handing them over."),
                new WasteItem("CFL bulb", WasteType.E_WASTE, RED, true, 0,
                        "Contains mercury. Do not break it and hand it to an e-waste collector.")
        ));
    }
}
