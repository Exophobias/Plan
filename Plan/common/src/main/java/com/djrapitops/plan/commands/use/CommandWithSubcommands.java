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
import com.djrapitops.plan.settings.locale.lang.CommandLang;
import com.djrapitops.plan.utilities.dev.Untrusted;
import com.djrapitops.plan.utilities.java.TriConsumer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.BiPredicate;
import java.util.stream.Collectors;

public class CommandWithSubcommands extends Subcommand {

    private final List<Subcommand> subcommands;
    private BiConsumer<CMDSender, Arguments> fallback;
    private TriConsumer<RuntimeException, CMDSender, Arguments> exceptionHandler;
    private ColorScheme colors;
    private String commandPath;
    private static final int HELP_PAGE_SIZE = 8;

    private final Locale locale;

    private CommandWithSubcommands(Locale locale) {
        this.locale = locale;
        subcommands = new ArrayList<>();
    }

    public static Builder builder(Locale locale) {
        return new Builder(locale);
    }

    private List<Subcommand> getPermittedSubcommands(CMDSender sender) {
        return subcommands.stream().filter(sender::hasAllPermissionsFor).collect(Collectors.toList());
    }

    public List<Subcommand> getSubcommands() {
        return subcommands;
    }

    public Optional<Subcommand> findSubCommand(@Untrusted Arguments arguments) {
        return arguments.get(0).flatMap(alias -> {
            for (Subcommand subcommand : subcommands) {
                if (subcommand.getAliases().contains(alias)) {
                    return Optional.of(subcommand);
                }
            }
            return Optional.empty();
        });
    }

    private record HelpEntry(String form, String description) {}

    private String otherPermission(Subcommand command) {
        return switch (command.getPrimaryAlias()) {
            case "player" -> "plan.player.other";
            case "ingame" -> "plan.ingame.other";
            case "json" -> "plan.json.other";
            case "unregister" -> "plan.unregister.other";
            default -> null;
        };
    }

    private List<List<HelpEntry>> helpSections(CMDSender sender) {
        List<HelpEntry> ordinary = new ArrayList<>();
        List<HelpEntry> staff = new ArrayList<>();
        for (Subcommand command : getPermittedSubcommands(sender)) {
            if (command.getDescription() == null) continue;
            String alias = command.getPrimaryAlias();
            String args = command.getArgumentsAsString();
            String form = commandPath + " " + alias + (args.isBlank() ? "" : " " + args);
            boolean playerCommand = !commandPath.contains(" ")
                    && List.of("player", "ingame", "json", "register", "unregister").contains(alias);
            String other = otherPermission(command);
            if (playerCommand) {
                ordinary.add(new HelpEntry(other == null ? form : commandPath + " " + alias, command.getDescription()));
                if (other != null && sender.hasPermission(other)) staff.add(new HelpEntry(form, command.getDescription()));
            } else {
                staff.add(new HelpEntry(form, command.getDescription()));
            }
        }
        return List.of(ordinary, staff);
    }

    private int helpPages(List<HelpEntry> entries) {
        return (entries.size() + HELP_PAGE_SIZE - 1) / HELP_PAGE_SIZE;
    }

    private List<String> helpOptions(CMDSender sender) {
        List<List<HelpEntry>> sections = helpSections(sender);
        int total = helpPages(sections.get(0)) + helpPages(sections.get(1));
        List<String> options = new ArrayList<>();
        for (int page = 1; page <= Math.max(1, total); page++) options.add(Integer.toString(page));
        if (!sections.get(1).isEmpty()) options.add("staff");
        return options;
    }

    private void setCommandPath(String path) {
        commandPath = path;
        for (Subcommand command : subcommands) {
            if (command instanceof CommandWithSubcommands nested) nested.setCommandPath(path + " " + nested.getPrimaryAlias());
        }
    }

    public void onHelp(CMDSender sender, @Untrusted Arguments arguments) {
        List<List<HelpEntry>> sections = helpSections(sender);
        int ordinaryPages = helpPages(sections.get(0));
        int total = Math.max(1, ordinaryPages + helpPages(sections.get(1)));
        String requested = arguments.get(1).orElse("1");
        int page = 1;
        if ("staff".equalsIgnoreCase(requested)) {
            if (sections.get(1).isEmpty()) {
                sender.send(locale.getString(CommandLang.FAIL_NO_PERMISSION));
                return;
            }
            page = ordinaryPages + 1;
        } else {
            try {
                page = Integer.parseInt(requested);
            } catch (NumberFormatException invalid) {
                sender.send("§cInvalid help page.");
            }
        }
        page = Math.max(1, Math.min(total, page));
        boolean staffPage = page > ordinaryPages && !sections.get(1).isEmpty();
        List<HelpEntry> entries = sections.get(staffPage ? 1 : 0);
        int offset = ((staffPage ? page - ordinaryPages : page) - 1) * HELP_PAGE_SIZE;
        MessageBuilder message = sender.buildMessage().addPart("§8---------- §aPlan" + (staffPage ? " Staff" : "")
                + (total > 1 ? " §8(§f" + page + "§8/§f" + total + "§8)" : "") + " §8----------").newLine();
        for (int index = offset; index < Math.min(offset + HELP_PAGE_SIZE, entries.size()); index++) {
            HelpEntry entry = entries.get(index);
            message.addPart("§a/" + entry.form() + " §8- §7" + entry.description()).newLine();
        }
        message.addPart(page < total
                ? "§8---------- §a/" + commandPath + " help " + (page + 1) + " §7for more §8----------"
                : "§8----------------------------------------").send();
    }

    public void onInDepthHelp(CMDSender sender) {
        onHelp(sender, new Arguments(new String[]{"help"}));
    }

    public void onCommand(CMDSender sender, @Untrusted Arguments arguments) {
        if (sender.isMissingPermissionsFor(this)) {
            sender.send(locale.getString(CommandLang.FAIL_NO_PERMISSION) + " " + getRequiredPermissions());
            return;
        }
        try {
            executeCommand(sender, arguments);
        } catch (RuntimeException e) {
            exceptionHandler.accept(e, sender, arguments);
        }
    }

    public void executeCommand(CMDSender sender, @Untrusted Arguments arguments) {
        @Untrusted Optional<String> gotAlias = arguments.get(0);
        if (gotAlias.isPresent()) {
            @Untrusted String alias = gotAlias.get();
            if ("help".equals(alias)) {
                onHelp(sender, arguments);
                return;
            } else if ("?".equals(alias)) {
                onInDepthHelp(sender);
                return;
            } else {
                for (Subcommand subcommand : subcommands) {
                    if (subcommand.getAliases().contains(alias)) {
                        if (sender.isMissingPermissionsFor(subcommand)) {
                            sender.send(locale.getString(CommandLang.FAIL_NO_PERMISSION) + " " + subcommand.getRequiredPermissions());
                            return;
                        }
                        subcommand.getExecutor().accept(sender, arguments.removeFirst());
                        return;
                    }
                }
            }
        }
        // A bad alias explains the error before showing only the viewer's permitted help.
        if (gotAlias.isPresent() && !gotAlias.get().isBlank()) sender.send("§cUnknown command.");
        fallback.accept(sender, arguments);
    }

    public List<String> onTabComplete(CMDSender sender, @Untrusted Arguments arguments) {
        if (sender.isMissingPermissionsFor(this)) return Collections.emptyList();
        @Untrusted Optional<String> gotAlias = arguments.get(0);
        List<String> options = new ArrayList<>();
        if (gotAlias.filter("help"::equalsIgnoreCase).isPresent()) {
            String prefix = arguments.get(1).orElse("");
            return helpOptions(sender).stream().filter(option -> option.startsWith(prefix)).toList();
        }
        if (gotAlias.isPresent()) {
            subcommandsLoop:
            for (Subcommand subcommand : subcommands) {
                if (sender.isMissingPermissionsFor(subcommand)) {
                    continue;
                }
                for (String alias : subcommand.getAliases()) {
                    if (alias.equals(gotAlias.get())) {
                        options.addAll(subcommand.getArgumentResolver().apply(sender, arguments.removeFirst()));
                        break subcommandsLoop;
                    } else if (alias.startsWith(gotAlias.get())) {
                        options.add(alias);
                    }
                }
            }
        } else {
            for (Subcommand subcommand : getPermittedSubcommands(sender)) {
                options.add(subcommand.getPrimaryAlias());
            }
        }
        Collections.sort(options);
        return options;
    }

    public static class Builder extends Subcommand.Builder<Builder> {
        private final CommandWithSubcommands command;

        private Builder(Locale locale) {
            this(new CommandWithSubcommands(locale));
        }

        private Builder(CommandWithSubcommands command) {
            super(command);
            this.command = command;
        }

        public Builder subcommand(Subcommand subcommand) {
            if (subcommand != null) {
                command.subcommands.add(subcommand);
            }
            return this;
        }

        public Builder subcommandOnCondition(boolean condition, Subcommand subcommand) {
            if (condition) command.subcommands.add(subcommand);
            return this;
        }

        public Builder fallback(BiConsumer<CMDSender, Arguments> executor) {
            command.fallback = executor;
            return this;
        }

        public Builder fallbackOrHelpFallback(
                BiPredicate<CMDSender, Arguments> canBeUsed,
                BiConsumer<CMDSender, Arguments> executor
        ) {
            return fallback((sender, arguments) -> {
                if (canBeUsed.test(sender, arguments)) {
                    executor.accept(sender, arguments);
                } else {
                    command.onHelp(sender, arguments);
                }
            });
        }

        public Builder exceptionHandler(TriConsumer<RuntimeException, CMDSender, Arguments> exceptionHandler) {
            command.exceptionHandler = exceptionHandler;
            return this;
        }

        public Builder colorScheme(ColorScheme colors) {
            command.colors = colors;
            return this;
        }

        @Override
        public CommandWithSubcommands build() {
            super.onCommand(command::onCommand);
            super.onTabComplete(command::onTabComplete);
            super.build();
            if (command.fallback == null) fallback(command::onHelp);
            if (command.exceptionHandler == null) exceptionHandler((error, sender, arguments) -> {throw error;});
            if (command.colors == null) colorScheme(new ColorScheme("§2", "§7", "§f"));
            command.setCommandPath(command.getPrimaryAlias());
            return command;
        }
    }
}
