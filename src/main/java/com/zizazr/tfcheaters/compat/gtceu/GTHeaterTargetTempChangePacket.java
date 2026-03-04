package com.zizazr.tfcheaters.compat.gtceu;

import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.common.network.GTNetwork;
import com.zizazr.tfcheaters.compat.gtceu.machines.ElectricHeaterMachine;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.NetworkEvent;


public class GTHeaterTargetTempChangePacket implements GTNetwork.INetPacket {

    private final float targetTemp;
    private final BlockPos pos;

    public GTHeaterTargetTempChangePacket(float targetTemp, BlockPos pos) {
        this.targetTemp = targetTemp;
        this.pos = pos;
    }

    public GTHeaterTargetTempChangePacket(FriendlyByteBuf buf) {
        this.targetTemp = buf.readFloat();
        this.pos = buf.readBlockPos();
    }

    @Override
    public void encode(FriendlyByteBuf buffer) {
        buffer.writeFloat(targetTemp);
        buffer.writeBlockPos(pos);
    }

    @Override
    public void execute(NetworkEvent.Context context) {
        ServerPlayer player = context.getSender();
        assert player != null;
        Level level = player.level();

        MetaMachine machine = MetaMachine.getMachine(level, pos);

        if (machine instanceof ElectricHeaterMachine heater) {
            heater.setTargetHeatPercent(targetTemp);
        }
    }

}
