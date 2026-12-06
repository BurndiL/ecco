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

    part def Platform {
        attribute platformName : ScalarValues::String;
        attribute massLimit : ScalarValues::Real;
        item latestTelemetry : Telemetry;
        port dataPort : DataPort;
    }

    part def GroundStation :> Platform {
        :>> platformName = "Tartu";
        :>> massLimit = 12000.0;
    }

    part def Spacecraft :> Platform {
        :>> platformName = "Orion";
        :>> massLimit = 2400.0;
        action operation : OperateObservatory;
    }

    part groundStation : GroundStation;
    part spacecraft : Spacecraft;

    connection downlink : ObservatoryLink {
        end part sender ::> spacecraft;
        end part receiver ::> groundStation;
        :>> bandwidth = 850.0;
    }
    flow of Telemetry from spacecraft.dataPort to groundStation.dataPort;
}
