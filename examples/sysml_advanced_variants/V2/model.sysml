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

    part def Platform {
        attribute platformName : ScalarValues::String;
        attribute massLimit : ScalarValues::Real;
        item latestTelemetry : Telemetry;
    }

    part def GroundStation :> Platform {
        :>> platformName = "Tartu";
        :>> massLimit = 12000.0;
    }

    part def Spacecraft :> Platform {
        :>> platformName = "Orion";
        :>> massLimit = 2400.0;
    }

    part groundStation : GroundStation;
    part spacecraft : Spacecraft;
}
