package ObservatoryMission {
    item def Telemetry {
        attribute timestamp : ScalarValues::String;
        attribute confidence : ScalarValues::Real;
    }

    item def SciencePacket {
        attribute exposureTime : ScalarValues::Real;
        attribute spectralBand : ScalarValues::String;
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

    constraint def ValidTelemetry {
        confidence >= 0.0
    }

    requirement def TelemetryReliability {
        subject spacecraft : Spacecraft;
        attribute confidenceActual : ScalarValues::Real;
        attribute confidenceLimit : ScalarValues::Real;
        require constraint {
            confidenceActual >= confidenceLimit
        }
    }

    part def Platform {
        attribute platformName : ScalarValues::String;
        attribute massLimit : ScalarValues::Real;
    }

    part def GroundStation :> Platform {
        :>> platformName = "Tartu";
        :>> massLimit = 12000.0;
        state lifecycle : ObservatoryLifecycle;
        satisfy TelemetryReliability;
    }

    part def Spacecraft :> Platform {
        :>> platformName = "Orion";
        :>> massLimit = 2400.0;
        action operation : OperateObservatory;
        state lifecycle : ObservatoryLifecycle;
        item latestTelemetry : Telemetry;
        constraint validTelemetry : ValidTelemetry;
        satisfy TelemetryReliability;
    }

    part primaryGroundStation : GroundStation;
    part spacecraft : Spacecraft;
}
