package com.pinkmandarin.sct.intellij;

import com.intellij.notification.NotificationGroupManager;
import com.intellij.openapi.actionSystem.ActionManager;
import com.intellij.openapi.fileChooser.FileSaverDescriptor;
import com.intellij.testFramework.fixtures.BasePlatformTestCase;
import com.pinkmandarin.sct.intellij.editor.SctEditorProvider;
import com.pinkmandarin.sct.intellij.editor.SpringMetadataService;

/**
 * Smoke tests that run on the target IntelliJ Platform, verifying that the plugin's
 * declarations resolve and that the platform APIs it binds to exist at runtime.
 */
public class SctPluginTest extends BasePlatformTestCase {

    public void testActionsAreRegistered() {
        var actionManager = ActionManager.getInstance();
        for (var id : new String[]{
                "com.pinkmandarin.sct.GenerateYaml",
                "com.pinkmandarin.sct.YamlLens",
                "com.pinkmandarin.sct.OpenTableEditor",
                "com.pinkmandarin.sct.MigrateToMarkdown"}) {
            assertNotNull("action not registered: " + id, actionManager.getAction(id));
        }
    }

    public void testProjectServicesLoad() {
        assertNotNull(SctSettings.getInstance(getProject()));
        assertNotNull(SctFileWatcher.getInstance(getProject()));
        assertNotNull(SpringMetadataService.getInstance(getProject()));
    }

    public void testNotificationGroupIsRegistered() {
        assertNotNull(NotificationGroupManager.getInstance().getNotificationGroup("sct"));
    }

    public void testEditorProviderAcceptsMasterFiles() {
        var provider = new SctEditorProvider();
        var byName = myFixture.addFileToProject("master-config.md", "# empty").getVirtualFile();
        var byContent = myFixture.addFileToProject("notes.md", "| env | dev |\n").getVirtualFile();
        var unrelated = myFixture.addFileToProject("README.md", "# readme").getVirtualFile();

        assertTrue("filename heuristic", provider.accept(getProject(), byName));
        assertTrue("content marker", provider.accept(getProject(), byContent));
        assertFalse("unrelated markdown", provider.accept(getProject(), unrelated));
    }

    /**
     * The migrate action binds to FileSaverDescriptor(title, description, extension), which only
     * exists since 2025.1 — this fails with NoSuchMethodError if the plugin runs on an older IDE.
     */
    public void testFileSaverDescriptorConstructorResolves() {
        assertNotNull(new FileSaverDescriptor("title", "", "md"));
    }
}
