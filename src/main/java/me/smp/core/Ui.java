package me.smp.core;

import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.registry.data.dialog.ActionButton;
import io.papermc.paper.registry.data.dialog.DialogBase;
import io.papermc.paper.registry.data.dialog.action.DialogAction;
import io.papermc.paper.registry.data.dialog.body.DialogBody;
import io.papermc.paper.registry.data.dialog.input.DialogInput;
import io.papermc.paper.registry.data.dialog.type.DialogType;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickCallback;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.object.ObjectContents;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.time.Duration;
import java.util.List;
import java.util.function.Consumer;

/** All menus are vanilla Dialog screens, not chest inventories. */
final class Ui {
    static final TextColor ACCENT = TextColor.color(0x7DD3FC);

    static Component title(String s) {
        return Component.text("✦ " + s + " ✦", ACCENT).decorate(TextDecoration.BOLD);
    }

    static Component sprite(String block) {
        return Component.object(ObjectContents.sprite(Key.key("minecraft:blocks"), Key.key("minecraft:block/" + block)))
                .color(NamedTextColor.WHITE);
    }

    static DialogBody line(Component c) {
        return DialogBody.plainMessage(c, 300);
    }

    static DialogBody item(ItemStack stack, Component label) {
        return DialogBody.item(stack).description(DialogBody.plainMessage(label, 220)).showTooltip(false).build();
    }

    static ActionButton button(Main plugin, Component label, int width, Consumer<Player> run) {
        return input(plugin, label, width, (p, value) -> run.accept(p));
    }

    /** A button that also receives the text typed in the "value" input, if there is one. */
    static ActionButton input(Main plugin, Component label, int width, java.util.function.BiConsumer<Player, String> run) {
        DialogAction action = DialogAction.customClick((view, audience) -> {
            if (!(audience instanceof Player p)) return;
            String value = view.getText("value");
            Bukkit.getScheduler().runTask(plugin, () -> {
                if (p.isOnline()) run.accept(p, value);
            });
        }, ClickCallback.Options.builder().uses(1).lifetime(Duration.ofMinutes(5)).build());
        return ActionButton.create(label, null, width, action);
    }

    static ActionButton close() {
        return ActionButton.create(Component.text("Close", NamedTextColor.GRAY), null, 150, null);
    }

    static void menu(Player p, String title, List<DialogBody> body, List<ActionButton> buttons, int columns) {
        p.showDialog(Dialog.create(f -> f.empty()
                .base(DialogBase.builder(title(title)).body(body).build())
                .type(DialogType.multiAction(buttons).columns(columns).exitAction(close()).build())));
    }

    static void confirm(Player p, String title, List<DialogBody> body, ActionButton yes, ActionButton no) {
        p.showDialog(Dialog.create(f -> f.empty()
                .base(DialogBase.builder(title(title)).body(body).build())
                .type(DialogType.confirmation(yes, no))));
    }

    static void ask(Player p, String title, String label, String initial, ActionButton save, ActionButton back) {
        p.showDialog(Dialog.create(f -> f.empty()
                .base(DialogBase.builder(title(title))
                        .inputs(List.of(DialogInput.text("value", Component.text(label)).initial(initial).maxLength(24).build()))
                        .build())
                .type(DialogType.confirmation(save, back))));
    }
}
