package com.superbia.integration.common;

import com.superbia.api.GuideApi;
import com.superbia.api.GuideCategory;
import com.superbia.api.GuideEntry;
import com.superbia.integration.Integrations;
import java.util.List;
import net.minecraft.resources.ResourceLocation;

/** Registers one Intro guide entry for each installed optional integration. */
public final class IntegrationGuideEntries {
    public static final String PROJECTE_ENTRY_ID = "integration_projecte";
    public static final String CREATE_ENTRY_ID = "integration_create";
    public static final String AE2_ENTRY_ID = "integration_ae2";
    public static final String IRIS_ENTRY_ID = "integration_iris";
    public static final String MEKANISM_ENTRY_ID = "integration_mekanism";
    public static final String FARMERSDELIGHT_ENTRY_ID = "integration_farmersdelight";

    private IntegrationGuideEntries() {
    }

    public static void register() {
        boolean projecte = false;
        boolean create = false;
        boolean ae2 = false;
        boolean iris = false;
        boolean mekanism = false;
        boolean farmersdelight = false;
        if (Integrations.isIntegrationSupported("projecte")) {
            projecte = GuideApi.register(projecteEntry());
        }
        if (Integrations.isIntegrationSupported("create")) {
            create = GuideApi.register(createEntry());
        }
        if (Integrations.isIntegrationSupported("ae2")) {
            ae2 = GuideApi.register(ae2Entry());
        }
        if (Integrations.isIntegrationSupported("iris")) {
            iris = GuideApi.register(irisEntry());
        }
        if (Integrations.isIntegrationSupported("mekanism")) {
            mekanism = GuideApi.register(mekanismEntry());
        }
        if (Integrations.isIntegrationSupported("farmersdelight")) {
            farmersdelight = GuideApi.register(farmersDelightEntry());
        }
        IntegrationLog.info("guide entries registered to core API (projecte={}, create={}, ae2={}, iris={}, mekanism={}, farmersdelight={})",
                projecte, create, ae2, iris, mekanism, farmersdelight);
    }

    private static GuideEntry projecteEntry() {
        return new GuideEntry(
                PROJECTE_ENTRY_ID,
                GuideCategory.INTRO,
                2,
                id("projecte", "dark_matter"),
                List.of(
                        id("projecte", "dark_matter"),
                        id("projecte", "red_matter"),
                        id("superbia", "superbia_ingot"),
                        id("superbia", "superbia_nugget"),
                        id("superbia", "superbia_block"),
                        id("superbia", "artificial_bedrock"),
                        id("superbia", "pride_diamond_core"),
                        id("superbia", "galaxy_in_jar"),
                        id("superbia", "tiny_artificial_blackhole"),
                        id("superbia", "artificial_dark_matter")
                ),
                List.of(),
                List.of(),
                List.of("projecte", "emc", "等价交换"),
                ""
        );
    }

    private static GuideEntry createEntry() {
        return new GuideEntry(
                CREATE_ENTRY_ID,
                GuideCategory.INTRO,
                3,
                id("create", "goggles"),
                List.of(
                        id("create", "goggles"),
                        id("superbia", "superbia_helmet"),
                        id("superbia", "artificial_bedrock_helmet"),
                        id("superbia", "dark_matter_lab"),
                        id("superbia", "pride_matter_compressor"),
                        id("superbia", "pride_origin_analyst"),
                        id("superbia", "nether_pressure_core")
                ),
                List.of(
                        id("superbia_integration", "create/goggles_install")
                ),
                List.of(),
                List.of("create", "goggles", "工程师护目镜", "机械动力"),
                ""
        );
    }

    private static GuideEntry ae2Entry() {
        return new GuideEntry(
                AE2_ENTRY_ID,
                GuideCategory.INTRO,
                4,
                id("ae2", "storage_bus"),
                List.of(
                        id("ae2", "storage_bus"),
                        id("superbia", "artificial_blackhole_interface"),
                        id("superbia", "artificial_blackhole_drive_array"),
                        id("superbia", "artificial_blackhole_drive")
                ),
                List.of(),
                List.of(),
                List.of("ae2", "applied energistics", "storage bus", "me storage bus", "应用能源", "存储总线", "黑洞存储"),
                ""
        );
    }

    private static GuideEntry irisEntry() {
        return new GuideEntry(
                IRIS_ENTRY_ID,
                GuideCategory.INTRO,
                5,
                id("superbia", "artificial_dark_matter_shield"),
                List.of(
                        id("superbia", "artificial_dark_matter_shield"),
                        id("superbia", "unstable_superbia_bomb"),
                        id("superbia", "superbia_chestplate"),
                        id("superbia", "superbia_sword")
                ),
                List.of(),
                List.of(),
                List.of("iris", "shader", "shaders", "shaderpack", "光影", "光影包", "回退"),
                ""
        );
    }

    private static GuideEntry mekanismEntry() {
        return new GuideEntry(
                MEKANISM_ENTRY_ID,
                GuideCategory.INTRO,
                6,
                id("superbia", "superbia_chestplate"),
                List.of(
                        id("superbia", "superbia_helmet"),
                        id("superbia", "superbia_chestplate"),
                        id("superbia", "superbia_leggings"),
                        id("superbia", "superbia_boots")
                ),
                List.of(),
                List.of(),
                List.of("mekanism", "radiation", "rad", "辐射", "辐射防护"),
                ""
        );
    }

    private static GuideEntry farmersDelightEntry() {
        return new GuideEntry(
                FARMERSDELIGHT_ENTRY_ID,
                GuideCategory.INTRO,
                7,
                id("superbia_integration", "superbia_knife"),
                List.of(
                        id("superbia_integration", "artificial_bedrock_knife"),
                        id("superbia_integration", "superbia_knife")
                ),
                List.of(
                        id("superbia_integration", "artificial_bedrock_knife_smithing"),
                        id("superbia_integration", "farmersdelight/superbia_knife")
                ),
                List.of(),
                List.of("farmersdelight", "farmer's delight", "knife", "农夫乐事", "乐事", "小刀"),
                ""
        );
    }

    private static ResourceLocation id(String namespace, String path) {
        return ResourceLocation.fromNamespaceAndPath(namespace, path);
    }
}
