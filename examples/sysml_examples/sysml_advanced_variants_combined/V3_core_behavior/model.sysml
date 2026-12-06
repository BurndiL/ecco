package ObservatoryMission {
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

    part def Platform {
        attribute platformName : ScalarValues::String;
        attribute massLimit : ScalarValues::Real;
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
}
