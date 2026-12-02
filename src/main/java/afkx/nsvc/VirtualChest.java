package afkx.nsvc;

import net.minecraft.nbt.*;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import java.util.UUID;

public class VirtualChest extends SimpleContainer {
    private final String name;
    private final Size chestSize;
          private UUID owner;
    private final boolean isPublic;
    private boolean pendingDeletion;
    private long deletionStartTime;

    /**
 * 把箱子转移给新的所有者。
 * @param newOwner 新所有者的 UUID
 */
public void transferTo(UUID newOwner) {
    this.owner = newOwner;
    this.pendingDeletion = false;
    this.deletionStartTime = 0;
}

    public enum Size {
        SMALL(27), LARGE(54);
        private final int slots;
        Size(int slots) { this.slots = slots; }
        public int getSlots() { return slots; }
        public String getDisplayName() { return this == SMALL ? "small" : "large"; }
    }
    public VirtualChest(String name, Size size) { this(name, size, null, true); }
    public VirtualChest(String name, Size size, UUID owner) { this(name, size, owner, false); }
    private VirtualChest(String name, Size size, UUID owner, boolean isPublic) {
        super(size.getSlots());
        this.name = name; this.chestSize = size; this.owner = owner; this.isPublic = isPublic;
    }
    public String getName() { return name; }
    public Size getChestSize() { return chestSize; }
    public UUID getOwner() { return owner; }
    public boolean isPublic() { return isPublic; }
    public boolean isPendingDeletion() { return pendingDeletion; }
    public long getDeletionStartTime() { return deletionStartTime; }
    public void setPendingDeletion(boolean pending, long startTime) { this.pendingDeletion = pending; this.deletionStartTime = startTime; }

    public CompoundTag writeNbt(CompoundTag nbt) {
        nbt.putString("name", name);
        nbt.putString("size", chestSize.name());
        nbt.putBoolean("public", isPublic);
        if (owner != null) nbt.putUUID("owner", owner);
        nbt.putBoolean("pendingDeletion", pendingDeletion);
        if (pendingDeletion) nbt.putLong("deletionStartTime", deletionStartTime);
        ListTag items = new ListTag();
        for (int i = 0; i < chestSize.getSlots(); i++) {
            ItemStack stack = getItem(i);
            if (!stack.isEmpty()) {
                CompoundTag itemTag = new CompoundTag();
                itemTag.putInt("Slot", i);
                stack.save(itemTag);
                items.add(itemTag);
            }
        }
        nbt.put("Items", items);
        return nbt;
    }

    public static VirtualChest fromNbt(CompoundTag nbt) {
        String name = nbt.getString("name");
        String sizeStr = nbt.getString("size");
        boolean isPublic = nbt.getBoolean("public");
        UUID owner = nbt.hasUUID("owner") ? nbt.getUUID("owner") : null;
        Size size = Size.valueOf(sizeStr);
        VirtualChest chest = new VirtualChest(name, size, owner, isPublic);
        chest.pendingDeletion = nbt.getBoolean("pendingDeletion");
        if (chest.pendingDeletion) chest.deletionStartTime = nbt.getLong("deletionStartTime");
        ListTag items = nbt.getList("Items", 10);
        for (int i = 0; i < items.size(); i++) {
            CompoundTag itemTag = items.getCompound(i);
            int slot = itemTag.getInt("Slot");
            ItemStack stack = ItemStack.of(itemTag);
            if (slot >= 0 && slot < chest.chestSize.getSlots()) {
                chest.setItem(slot, stack);
            }
        }
        return chest;
    }
}