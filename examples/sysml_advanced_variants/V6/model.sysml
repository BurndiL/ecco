package ObservatoryMission {
    public import ScalarValues::*;
    alias AngleValue for ScalarValues::Real;

    item def Telemetry {
        attribute timestamp : ScalarValues::String;
        attribute confidence : ScalarValues::Real;
    }

    item def SciencePacket :> Telemetry {
        attribute exposureTime : ScalarValues::Real;
        attribute spectralBand : ScalarValues::String;
    }

    item def Command {
        attribute commandName : ScalarValues::String;
        attribute priority : ScalarValues::Integer;
    }

    port def DataPort {
        out telemetryOut : Telemetry;
        in telemetryIn : Telemetry;
        in scienceIn : SciencePacket;
        in commandIn : Command;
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
        state safeMode;
        transition idleToAcquiring first idle then acquiring;
        transition acquiringToTransmitting first acquiring then transmitting;
        transition transmittingToSafeMode first transmitting then safeMode;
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

    requirement def LinkCapacity {
        subject link : ObservatoryLink;
        require constraint {
            link.bandwidth >= 800.0
        }
    }

    requirement def SafeOperation {
        subject spacecraft : Spacecraft;
        require constraint {
            spacecraft.massLimit <= 2500.0
        }
    }

    part def Platform {
        attribute platformName : ScalarValues::String;
        attribute massLimit : ScalarValues::Real;
        item latestTelemetry : Telemetry;
        port dataPort : DataPort;
    }

    part def GroundStation :> Platform {
        :>> platformName = "Tartu";
        :>> massLimit = 12000.0;
        state lifecycle : ObservatoryLifecycle;
        satisfy TelemetryReliability;
    }

    part def BackupGroundStation :> GroundStation {
        :>> platformName = "Canberra";
        :>> massLimit = 11500.0;
    }

    part def Spacecraft :> Platform {
        :>> platformName = "Orion";
        :>> massLimit = 2400.0;
        action operation : OperateObservatory;
        state lifecycle : ObservatoryLifecycle;
        constraint validTelemetry : ValidTelemetry;
        satisfy TelemetryReliability;
        satisfy SafeOperation;
    }

    part primaryGroundStation : GroundStation;
    part backupGroundStation : BackupGroundStation;
    part spacecraft : Spacecraft;

    connection primaryDownlink : ObservatoryLink {
        end part sender ::> spacecraft;
        end part receiver ::> primaryGroundStation;
        :>> bandwidth = 850.0;
    }
    connection backupDownlink : ObservatoryLink {
        end part sender ::> spacecraft;
        end part receiver ::> backupGroundStation;
        :>> bandwidth = 800.0;
    }

    satisfy LinkCapacity by primaryDownlink;
    satisfy LinkCapacity by backupDownlink;
    flow of Telemetry from spacecraft.dataPort to primaryGroundStation.dataPort;
}
