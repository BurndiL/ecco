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
    }

    part commuterCar : Vehicle {
        :>> modelName = "Comet";
    }
}
