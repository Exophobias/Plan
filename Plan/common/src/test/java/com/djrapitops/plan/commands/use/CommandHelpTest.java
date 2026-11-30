/*
 *  This file is part of Player Analytics (Plan).
 *
 *  Plan is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU Lesser General Public License v3 as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  Plan is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU Lesser General Public License for more details.
 *
 *  You should have received a copy of the GNU Lesser General Public License
 *  along with Plan. If not, see <https://www.gnu.org/licenses/>.
 */
package com.djrapitops.plan.commands.use;

import com.djrapitops.plan.settings.locale.Locale;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

class CommandHelpTest {
    private static class Viewer implements CMDSender {
        final List<String> lines = new ArrayList<>();
        final Set<String> permissions;
        final boolean player;
        Viewer(boolean player, String... permissions) {
            this.player = player;
            this.permissions = new HashSet<>(List.of(permissions));
        }
        public MessageBuilder buildMessage() { return new ConsoleMessageBuilder(lines::add); }
        public Optional<String> getPlayerName() { return player ? Optional.of("Reader") : Optional.empty(); }
        public boolean hasPermission(String permission) { return permissions.contains(permission); }
        public Optional<UUID> getUUID() { return Optional.empty(); }
        public void send(String message) { lines.add(message); }
        public ChatFormatter getFormatter() { return new ConsoleChatFormatter(); }
        String text() { return String.join("\n", lines); }
    }

    private CommandWithSubcommands.Builder root() {
        return CommandWithSubcommands.builder(mock(Locale.class)).alias("plan").requirePermission("plan.command");
    }

    private Subcommand command(String name, String permission) {
        return Subcommand.builder().alias(name).requirePermission(permission).description("Description for " + name)
                .optionalArgument("target", "Target player").onCommand((sender, args) -> {}).build();
    }

    @Test void ordinaryUsersDoNotSeeStaffRowsOrOtherPlayerArguments() {
        CommandWithSubcommands command = root().subcommand(command("player", "plan.player.self"))
                .subcommand(command("reload", "plan.reload")).build();
        Viewer viewer = new Viewer(true, "plan.command", "plan.player.self");
        command.onCommand(viewer, new Arguments(new String[0]));
        assertTrue(viewer.text().contains("§a/plan player §8- §7"));
        assertFalse(viewer.text().contains("[target]"));
        assertFalse(viewer.text().contains("reload"));
        assertFalse(viewer.text().contains("for more"));
        assertFalse(command.onTabComplete(viewer, new Arguments(new String[0])).contains("reload"));
        assertEquals(List.of("1"), command.onTabComplete(viewer, new Arguments("help ")));
    }

    @Test void partialStaffAndOtherPlayerFormsStartOnSeparatePages() {
        CommandWithSubcommands command = root().subcommand(command("player", "plan.player.self"))
                .subcommand(command("reload", "plan.reload")).subcommand(command("disable", "plan.disable")).build();
        Viewer viewer = new Viewer(true, "plan.command", "plan.player.self", "plan.player.other", "plan.reload");
        command.onCommand(viewer, new Arguments("help"));
        assertFalse(viewer.text().contains("reload"));
        assertFalse(viewer.text().contains("[target]"));
        assertTrue(viewer.text().contains("/plan help 2"));
        viewer.lines.clear();
        command.onCommand(viewer, new Arguments("help staff"));
        assertTrue(viewer.text().contains("Plan Staff"));
        assertTrue(viewer.text().contains("/plan player [target]"));
        assertTrue(viewer.text().contains("reload"));
        assertFalse(viewer.text().contains("disable"));
        assertFalse(viewer.text().contains("for more"));
    }

    @Test void staffOnlyViewerStartsOnFirstStaffPageWithNoEmptyOrdinaryPage() {
        CommandWithSubcommands command = root().subcommand(command("reload", "plan.reload")).build();
        Viewer viewer = new Viewer(false, "plan.command", "plan.reload");
        command.onCommand(viewer, new Arguments(new String[0]));
        assertTrue(viewer.text().contains("Plan Staff"));
        assertTrue(viewer.text().contains("/plan reload"));
        assertFalse(viewer.text().contains("for more"));
    }

    @Test void directStaffNavigationAndDeniedAliasesNeverExecute() {
        AtomicBoolean ran = new AtomicBoolean();
        Subcommand reload = Subcommand.builder().aliases("reload", "rl").requirePermission("plan.reload")
                .description("Reload").onCommand((sender, args) -> ran.set(true)).build();
        CommandWithSubcommands command = root().subcommand(command("player", "plan.player.self")).subcommand(reload).build();
        Viewer viewer = new Viewer(true, "plan.command", "plan.player.self");
        command.onCommand(viewer, new Arguments("help staff"));
        assertFalse(viewer.text().contains("Reload"));
        command.onCommand(viewer, new Arguments("rl"));
        assertFalse(ran.get());
        assertFalse(command.onTabComplete(viewer, new Arguments("r")).contains("reload"));
        assertFalse(command.onTabComplete(viewer, new Arguments("help ")).contains("staff"));
    }

    @Test void pagesHaveEightEntriesAndClampToFilteredBounds() {
        CommandWithSubcommands.Builder builder = root();
        List<String> permissions = new ArrayList<>(List.of("plan.command"));
        for (int index = 0; index < 10; index++) {
            builder.subcommand(command("staff" + index, "plan.staff" + index));
            permissions.add("plan.staff" + index);
        }
        CommandWithSubcommands command = builder.build();
        Viewer viewer = new Viewer(true, permissions.toArray(String[]::new));
        command.onCommand(viewer, new Arguments("help 0"));
        assertEquals(8, viewer.text().lines().filter(line -> line.startsWith("§a/plan")).count());
        assertTrue(viewer.text().contains("/plan help 2"));
        viewer.lines.clear();
        command.onCommand(viewer, new Arguments("help 99"));
        assertEquals(2, viewer.text().lines().filter(line -> line.startsWith("§a/plan")).count());
        assertFalse(viewer.text().contains("for more"));
        viewer.lines.clear();
        command.onCommand(viewer, new Arguments("help banana"));
        assertTrue(viewer.text().contains("Invalid help page"));
        assertTrue(viewer.text().contains("staff0"));
    }

    @Test void unknownCommandsAndQuestionAliasUsePermittedHelp() {
        CommandWithSubcommands command = root().subcommand(command("player", "plan.player.self")).build();
        Viewer viewer = new Viewer(true, "plan.command", "plan.player.self");
        command.onCommand(viewer, new Arguments("unknown"));
        assertTrue(viewer.text().contains("Unknown command"));
        assertTrue(viewer.text().contains("/plan player"));
        viewer.lines.clear();
        command.onCommand(viewer, new Arguments("?"));
        assertTrue(viewer.text().contains("/plan player"));
    }

    @Test void nestedStaffHelpUsesItsFullCommandPath() {
        CommandWithSubcommands nested = CommandWithSubcommands.builder(mock(Locale.class)).alias("db")
                .requirePermission("plan.data.base").description("Database tools")
                .subcommand(command("restore", "plan.data.restore")).build();
        CommandWithSubcommands command = root().subcommand(nested).build();
        Viewer viewer = new Viewer(false, "plan.command", "plan.data.base", "plan.data.restore");
        command.onCommand(viewer, new Arguments("db help"));
        assertTrue(viewer.text().contains("/plan db restore"));
        assertTrue(viewer.text().contains("Plan Staff"));
    }
}
