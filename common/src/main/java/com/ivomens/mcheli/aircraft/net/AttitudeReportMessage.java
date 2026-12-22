package com.ivomens.mcheli.aircraft.net;

import com.ivomens.mcheli.core.sim.attitude.AttitudeReport;
import com.ivomens.mcheli.networking.MessageType;
import com.ivomens.mcheli.networking.ServerboundMessage;
import com.ivomens.mcheli.networking.codec.WireCodec;

/**
 * The attitude the pilot's client computed. The server queues it and applies it at the start of the
 * vehicle's next tick, dropping late and implausible reports.
 */
public record AttitudeReportMessage(AttitudeReport report) implements ServerboundMessage {

    /** The report itself stays free of Minecraft types, so its codec lives here. */
    private static final WireCodec<AttitudeReport> REPORT_CODEC = WireCodec.composite(
            WireCodec.VAR_INT, AttitudeReport::vehicleId,
            WireCodec.VAR_INT, AttitudeReport::sequence,
            WireCodec.FLOAT, AttitudeReport::yaw,
            WireCodec.FLOAT, AttitudeReport::pitch,
            WireCodec.FLOAT, AttitudeReport::roll,
            AttitudeReport::new);

    private static final WireCodec<AttitudeReportMessage> CODEC =
            REPORT_CODEC.map(AttitudeReportMessage::new, AttitudeReportMessage::report);

    public static final MessageType<AttitudeReportMessage> TYPE =
            MessageType.serverbound("aircraft/attitude_report", CODEC);

    @Override
    public MessageType<AttitudeReportMessage> messageType() {
        return TYPE;
    }
}
