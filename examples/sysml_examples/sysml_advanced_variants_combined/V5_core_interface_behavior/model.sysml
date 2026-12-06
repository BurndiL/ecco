package ObservatoryMission {
    item def Telemetry {
        attribute timestamp : ScalarValues::String;
        attribute confidence : ScalarValues::Real;
    }

    item def SciencePacket {
        attribute exposureTime : ScalarValues::Real;
        attribute spectralBand : ScalarValues::String;
    }

    port def DataPort {
        out telemetryOut : Telemetry;
        in telemetryIn : Telemetry;
        in scienceIn : SciencePacket;
    }

    connection def ObservatoryLink {
        end part sender : Platform;
        end part receiver : Platform;
        attribute bandwidth : ScalarValues::Real;
    }

    action def AcquireScience {
        in requestedExposure : ScalarValues::Real;
        out packet : SciencePacket;
    }

    action def OperateObservatory {
        action acquire : AcquireScience;
        action transmit {
            in packet : SciencePacket;
        }
        first acquire then transmit;
        perform transmit;
    }

    state def ObservatoryLifecycle {
        state idle;
        state acquiring;
        state transmitting;
        transition idleToAcquiring first idle then acquiring;
        transition acquiringToTransmitting first acquiring then transmitting;
    }

    part def Platform {
        attribute platformName : ScalarValues::String;
        attribute massLimit : ScalarValues::Real;
        port dataPort : DataPort;
    }

    part def GroundStation :> Platform {
        :>> platformName = "Tartu";
        :>> massLimit = 12000.0;
        state lifecycle : ObservatoryLifecycle;
    }

    part def Spacecraft :> Platform {
        :>> platformName = "Orion";
        :>> massLimit = 2400.0;
        action operation : OperateObservatory;
        state lifecycle : ObservatoryLifecycle;
    }

    part primaryGroundStation : GroundStation;
    part spacecraft : Spacecraft;

    connection downlink : ObservatoryLink {
        end part sender ::> spacecraft;
        end part receiver ::> primaryGroundStation;
        :>> bandwidth = 850.0;
    }
    flow of Telemetry from spacecraft.dataPort to primaryGroundStation.dataPort;
}
