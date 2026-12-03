package VehicleVariants {
    part def ElectricMotor {
        attribute maxPower : ScalarValues::Real;
    }

    part def CombustionEngine {
        attribute displacement : ScalarValues::Real;
    }

    part def Vehicle {
        attribute modelName : ScalarValues::String;

        variation part powertrain {
            variant part electricDrive : ElectricMotor;
            variant part combustionDrive : CombustionEngine;
        }
    }

    part commuterCar : Vehicle {
        :>> modelName = "Comet";
    }
}
