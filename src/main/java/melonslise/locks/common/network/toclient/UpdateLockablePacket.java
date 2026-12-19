package melonslise.locks.common.network.toclient;

import io.netty.buffer.ByteBuf;
import melonslise.locks.common.init.LocksCapabilities;
import net.minecraft.client.Minecraft;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class UpdateLockablePacket implements IMessage
{
	// Expandable
	private int networkID;
	private boolean locked;
	private boolean removalProtected;

	public UpdateLockablePacket() {}

	public UpdateLockablePacket(int networkID, boolean locked, boolean removalProtected)
	{
		this.networkID = networkID;
		this.locked = locked;
		this.removalProtected = removalProtected;
	}

	@Override
	public void fromBytes(ByteBuf buf)
	{
		this.networkID = buf.readInt();
		this.locked = buf.readBoolean();
		this.removalProtected = buf.readBoolean();
	}

	@Override
	public void toBytes(ByteBuf buf)
	{
		buf.writeInt(this.networkID);
		buf.writeBoolean(this.locked);
		buf.writeBoolean(this.removalProtected);
	}

	public static class Handler implements IMessageHandler<UpdateLockablePacket, IMessage>
	{
		@Override
		public IMessage onMessage(UpdateLockablePacket pkt, MessageContext ctx)
		{
			// Use runnable, lambda causes classloading issues
			Minecraft mc = Minecraft.getMinecraft();
			mc.addScheduledTask(new Runnable()
			{
				@Override
				public void run()
				{
					melonslise.locks.common.util.Lock lock = mc.world.getCapability(LocksCapabilities.LOCKABLE_HANDLER, null).getLoaded().get(pkt.networkID).lock;
					lock.setLocked(pkt.locked);
					lock.setRemovalProtected(pkt.removalProtected);
				}
			});
			return null;
		}
	}
}
