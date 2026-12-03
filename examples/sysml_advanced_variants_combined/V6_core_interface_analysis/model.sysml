package ObservatoryMission {
    item def Telemetry {
        attribute timestamp : ScalarValues::String;
        attribute confidence : ScalarValues::Real;
    }

    port def DataPort {
        out telemetryOut : Telemetry;
        in telemetryIn : Telemetry;
    }

    connection def ObservatoryLink {
        end part sender : Platform;
        end part receiver : Platform;
        attribute bandwidth : ScalarValues::Real;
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

    part def Platform {
        attribute platformName : ScalarValues::String;
        attribute massLimit : ScalarValues::Real;
        item latestTelemetry : Telemetry;
        port dataPort : DataPort;
    }

    part def GroundStation :> Platform {
        :>> platformName = "Tartu";
        :>> massLimit = 12000.0;
        satisfy TelemetryReliability;
    }

    part def Spacecraft :> Platform {
        :>> platformName = "Orion";
        :>> massLimit = 2400.0;
        constraint validTelemetry : ValidTelemetry;
        satisfy TelemetryReliability;
    }

    part primaryGroundStation : GroundStation;
    part spacecraft : Spacecraft;

    connection downlink : ObservatoryLink {
        end part sender ::> spacecraft;
        end part receiver ::> primaryGroundStation;
        :>> bandwidth = 850.0;
    }
    satisfy LinkCapacity by downlink;
    flow of Telemetry from spacecraft.dataPort to primaryGroundStation.dataPort;
}
