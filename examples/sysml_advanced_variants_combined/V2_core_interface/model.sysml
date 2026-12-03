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

    part def Platform {
        attribute platformName : ScalarValues::String;
        attribute massLimit : ScalarValues::Real;
        port dataPort : DataPort;
    }

    part def GroundStation :> Platform {
        :>> platformName = "Tartu";
        :>> massLimit = 12000.0;
    }

    part def Spacecraft :> Platform {
        :>> platformName = "Orion";
        :>> massLimit = 2400.0;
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
