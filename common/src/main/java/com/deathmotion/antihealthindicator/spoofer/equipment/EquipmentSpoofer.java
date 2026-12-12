package com.deathmotion.antihealthindicator.spoofer.equipment;

import com.deathmotion.antihealthindicator.settings.Settings;
import com.deathmotion.antihealthindicator.viewer.Viewer;
import com.deathmotion.conduit.api.event.ConduitListeners;
import com.deathmotion.conduit.api.event.ListenerRegistry;
import com.deathmotion.conduit.api.event.Priority;
import com.deathmotion.conduit.api.event.packet.context.ListenContext;
import com.deathmotion.conduit.api.packet.play.Play;
import com.deathmotion.conduit.api.packet.play.clientbound.SetEquipment;
import com.deathmotion.conduit.api.packet.play.clientbound.SetEquippedItem;
import com.deathmotion.conduit.api.user.Attachment;
import com.deathmotion.conduit.api.world.entity.EntityType;
import com.deathmotion.conduit.api.world.entity.equipment.EquipmentSlot;
import com.deathmotion.conduit.api.world.item.ItemStack;
import java.util.function.Supplier;

public final class EquipmentSpoofer implements ConduitListeners {
    private final Attachment<Viewer> viewers;
    private final Supplier<Settings> settings;
    private final ItemSpoofer items = new ItemSpoofer();

    public EquipmentSpoofer(Attachment<Viewer> viewers, Supplier<Settings> settings) {
        this.viewers = viewers;
        this.settings = settings;
    }

    @Override
    public void register(ListenerRegistry listeners) {
        listeners.listen(viewers, Play.Clientbound.SET_EQUIPMENT, Priority.LATEST, this::equipment);
        listeners.listen(viewers, Play.Clientbound.SET_EQUIPPED_ITEM, Priority.LATEST, this::equippedItem);
    }

    private void equipment(SetEquipment packet, Viewer viewer, ListenContext context) {
        Settings.Items settings = this.settings.get().items();
        if (!spoofs(packet.entityId(), viewer, settings)) {
            return;
        }
        boolean wolf = EntityType.WOLF.equals(viewer.user().entityType(packet.entityId()));
        for (EquipmentSlot slot : packet.slots()) {
            ItemStack stack = packet.item(slot);
            if (stack == null) {
                continue;
            }
            // wolf armour shows cracks from its damage
            boolean wolfArmor = wolf && slot.equals(EquipmentSlot.BODY);
            ItemStack spoofed = items.spoof(stack, slot, wolfArmor, settings);
            if (spoofed != stack) {
                packet.item(slot, spoofed);
            }
        }
    }

    private void equippedItem(SetEquippedItem packet, Viewer viewer, ListenContext context) {
        Settings.Items settings = this.settings.get().items();
        if (!spoofs(packet.entityId(), viewer, settings)) {
            return;
        }
        ItemStack stack = packet.item();
        ItemStack spoofed = items.spoof(stack, packet.slot(), false, settings);
        if (spoofed != stack) {
            packet.item(spoofed);
        }
    }

    private static boolean spoofs(int entityId, Viewer viewer, Settings.Items settings) {
        return settings.enabled()
                && !viewer.bypassed()
                && entityId != viewer.user().entityId();
    }
}
