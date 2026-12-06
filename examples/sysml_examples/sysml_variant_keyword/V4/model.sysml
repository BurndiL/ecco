package VehicleVariants {
    part def ElectricMotor {
        attribute maxPower : ScalarValues::Real;
    }

    part def CombustionEngine {
        attribute displacement : ScalarValues::Real;
    }

    part def HatchbackBody {
        attribute cargoVolume : ScalarValues::Real;
    }

    part def SedanBody {
        attribute cargoVolume : ScalarValues::Real;
    }

    part def TwoSeatCabin {
        attribute seatCount : ScalarValues::Integer;
    }

    part def FiveSeatCabin {
        attribute seatCount : ScalarValues::Integer;
    }

    part def FrontWheelDrive {
        attribute drivenWheels : ScalarValues::Integer;
    }

    part def AllWheelDrive {
        attribute drivenWheels : ScalarValues::Integer;
    }

    part def Vehicle {
        attribute modelName : ScalarValues::String;

        variation part powertrain {
            variant part electricDrive : ElectricMotor;
            variant part combustionDrive : CombustionEngine;
        }

        variation part bodyStyle {
            variant part hatchback : HatchbackBody;
            variant part sedan : SedanBody;
        }

        variation part seating {
            variant part twoSeat : TwoSeatCabin;
            variant part fiveSeat : FiveSeatCabin;
        }

        variation part driveLayout {
            variant part frontWheelDrive : FrontWheelDrive;
            variant part allWheelDrive : AllWheelDrive;
        }
    }

    part commuterCar : Vehicle {
        :>> modelName = "Comet";
    }
}
