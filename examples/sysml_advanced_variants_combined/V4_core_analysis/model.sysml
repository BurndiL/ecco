package ObservatoryMission {
    item def Telemetry {
        attribute timestamp : ScalarValues::String;
        attribute confidence : ScalarValues::Real;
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
        satisfy TelemetryReliability;
    }

    part def Spacecraft :> Platform {
        :>> platformName = "Orion";
        :>> massLimit = 2400.0;
        item latestTelemetry : Telemetry;
        constraint validTelemetry : ValidTelemetry;
        satisfy TelemetryReliability;
    }

    part primaryGroundStation : GroundStation;
    part spacecraft : Spacecraft;
}
