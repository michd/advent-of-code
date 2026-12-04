use std::collections::{HashSet, VecDeque};
use std::io;
use std::io::BufRead;

fn main() {
    let input = read_stdin();
    let output = process_part_one(input);
    println!("{output}");
}

fn process_part_one(input: Vec<String>) -> String {
    format!("Output")
}

fn process_part_two(input: Vec<String>) -> String {
    format!("Output")
}

fn read_stdin() -> Vec<String> {
    let stdin = io::stdin();
    return stdin.lock().lines().map(|l| l.unwrap()).collect();
}

// I guess maybe at some point a struct makes more sense, but this is pretty convenient for
// putting new ones together on the fly
// ore, clay, obsidian, geode
type MaterialInventory = (usize, usize, usize, usize);
type RobotInventory = (usize, usize, usize, usize);

type Inventory = (MaterialInventory, RobotInventory);

// Minutes passed, ... inventory
type State = (usize, Inventory);

const INIT_STATE: State = (
    0, // Minutes passed
    (
        (0, 0, 0, 0), // No materials
        (1, 0, 0, 0), // 1 Ore collecting robot, no others
    ),
);

// Bill of Materials to build a robot
#[derive(Debug, PartialEq)]
struct BOM {
    ore: usize,
    clay: usize,
    obsidian: usize,
}

impl BOM {
    fn have_everything(&self, inventory: &Inventory) -> bool {
        let (material, _) = inventory;
        let (i_ore, i_clay, i_obsidian, _) = material;

        *i_ore >= self.ore && *i_clay >= self.clay && *i_obsidian >= self.obsidian
    }
}


// Consumes given BOM's worth of materials from the inventory and returns the resulting left-over
// inventory.
// Note: this does not add a robot constructed from the BOM to the robot inventory, that must be
// done externally (this method is also not aware of what the BOM actually builds).
fn consume_bom(bom: &BOM, inventory: Inventory) -> Inventory {
    let (material, robots) = inventory;
    let (ore, clay, obsidian, geode) = material;

    ((ore - bom.ore, clay - bom.clay, obsidian - bom.obsidian, geode), robots)
}

fn collect_materials(inventory: Inventory) -> Inventory {
    let (material, robots) = inventory;
    let (ore, clay, obsidian, geode) = material;
    let (r_ore, r_clay, r_obsidian, r_geode) = robots;

    ((ore + r_ore, clay + r_clay, obsidian + r_obsidian, geode + r_geode), robots)
}

#[derive(Debug, PartialEq, Eq, Hash, Copy, Clone)]
enum Action {
    OnlyCollect,
    BuildOreRobot,
    BuildClayRobot,
    BuildObsidianRobot,
    BuildGeodeRobot,
}

#[derive(Debug, PartialEq)]
struct Blueprint {
    ore_robot: BOM,
    clay_robot: BOM,
    obsidian_robot: BOM,
    geode_robot: BOM,
}

#[derive(Debug, PartialEq)]
enum Outcome {
    Goal(State),
    Limit(State),
}

impl Outcome {
    fn unwrap(&self) -> State {
        match self {
            Self::Goal(state) => *state,
            Self::Limit(state) => *state,
        }
    }
}

impl Blueprint {
    fn parse(input: &str) -> Blueprint {
        // Split input by space and collect anything that parses as a number.
        // Note: this does not catch the number after "Blueprint" because it has a colon immediately
        // after, so that one doesn't parse as a number. Fortunately, we don't need that one anyway.
        let numbers = input
            .split(" ")
            .filter_map(|w| {
                usize::from_str_radix(w, 10).ok()
            })
            .collect::<Vec<usize>>();

        Blueprint {
            ore_robot: BOM { ore: numbers[0], clay: 0, obsidian: 0 },
            clay_robot: BOM { ore: numbers[1], clay: 0, obsidian: 0 },
            obsidian_robot: BOM { ore: numbers[2], clay: numbers[3], obsidian: 0 },
            geode_robot: BOM { ore: numbers[4], clay: 0, obsidian: numbers[5] },
        }
    }

    // Gets all available actions at our current state
    fn available_actions(&self, in_state: &State) -> Vec<Action> {
        let mut actions = vec![];
        let (_, inventory) = in_state;

        let (material, robots) = inventory;

        let (ore, clay, obsidian, geode) = robots;
        let (ore_r, clay_r, obsidian_r, geode_r) = robots;
        // Okay these need to be rearranged in priority.

        if self.geode_robot.have_everything(&inventory) {
            actions.push(Action::BuildGeodeRobot);
        }


        if *clay_r == 0 || *obsidian_r == 0 || *geode_r == 0 {
            actions.push(Action::OnlyCollect)
        }

        if self.geode_robot.have_everything(&inventory) {
            actions.push(Action::BuildGeodeRobot);
        }

        if self.obsidian_robot.have_everything(&inventory) {
            actions.push(Action::BuildObsidianRobot);
        }

        if self.clay_robot.have_everything(&inventory) {
            actions.push(Action::BuildClayRobot);
        }

        if self.ore_robot.have_everything(&inventory) {
            actions.push(Action::BuildOreRobot);
        }

        actions.push(Action::OnlyCollect);

        actions
    }

    // Executes a given action, spending 1 minute.
    // Updates inventory of materials and robots as well as time spent and returns resulting state.
    fn execute_action(&self, in_state: State, action: Action) -> State {
        let (time, inventory) = in_state;

        let (_, robots) = inventory;
        let (ore_r, clay_r, obsidian_r, geode_r) = robots;

        let updated_inventory = match action {
            Action::OnlyCollect => collect_materials(inventory),

            Action::BuildOreRobot => {

                // First consume material from inventory to build robot, then collect further
                // materials with robots we already have
                let (materials, _) = collect_materials(
                    consume_bom(&self.ore_robot, inventory)
                );

                // Add one ore robot
                (materials, (ore_r + 1, clay_r, obsidian_r, geode_r))
            }

            Action::BuildClayRobot => {
                let (materials, _) = collect_materials(
                    consume_bom(&self.clay_robot, inventory)
                );

                (materials, (ore_r, clay_r + 1, obsidian_r, geode_r))
            }

            Action::BuildObsidianRobot => {
                let (materials, _) = collect_materials(
                    consume_bom(&self.obsidian_robot, inventory)
                );

                (materials, (ore_r, clay_r, obsidian_r + 1, geode_r))
            }

            Action::BuildGeodeRobot => {
                let (materials, _) = collect_materials(
                    consume_bom(&self.geode_robot, inventory)
                );

                (materials, (ore_r, clay_r, obsidian_r, geode_r + 1))
            }
        };

        let out_state = (time + 1, updated_inventory);

        println!(
            "executed action: {:?} with in: {:?}, resulting in {:?}",
            action,
            in_state,
            out_state
        );

        out_state
    }

    fn max_number_of_geodes_gathered(&self) -> usize {
        let mut time = 0;
        let mut geodes = 0;

        let mut state = INIT_STATE;

        while time < 24 {
            state = self.work_to_geode_robot(state).unwrap();
            let (new_time, ((_, _, _, new_geodes), _)) = state;
            time = new_time;
            geodes = new_geodes;
        }

        geodes
    }

    fn work_to_first_clay_robot(&self, state: State) -> Outcome {
        let outcome = self.find_shortest_path(
            state,
            |s| { // goal_reached
                let (_, inventory) = s;
                let (_, robots) = inventory;
                let (_, clay_r, _, _) = robots;
                *clay_r == 1
            },
            |s| { // limit_reached
                let (time, _): &State = s;
                *time >= 24
            }
        );

        println!("first clay robot, outcome: {:?}", outcome);

        outcome
    }

    fn work_to_geode_robot(&self, state: State) -> Outcome {
        let (_, (_, (_, _, _, start_geode_robots))) = state;

        let outcome = self.find_shortest_path(
            state,
            |s| { // goal_reached
                let (_, inventory) = s;
                let (_, robots) = inventory;
                let (_, _, _, geode_r) = robots;

                *geode_r > start_geode_robots
            },
            |s| { // limit_reached
                let (time, _): &State = s;
                *time >= 24
            },
        );

        println!("work to geode, outcome: {:?}", outcome);
        outcome
    }

    // Find the shortest path to a goal decided by a lambda given.
    // Returns the state when the goal is reached, or None if a state is reached where
    // limit_reached returns true.
    fn find_shortest_path <T1, T2>(
        &self,
        start: State,
        goal_reached: T1,
        limit_reached: T2,
    ) -> Outcome
        where T1: Fn(&State) -> bool,
              T2: Fn(&State) -> bool
    {

        let mut queue = VecDeque::<(State, Action)>::new();
        let mut visited = HashSet::<(State, Action)>::new();

        queue.push_back((start, Action::OnlyCollect));

        loop {
            // I don't think this can technically happen
            // so there's no point trying to figure out what state should be contained in this case.
            // if queue.is_empty() { return Outcome::Limit() }

            let step = queue.pop_front().unwrap();

            if visited.contains(&step) { continue; }

            let (in_state, action) = &step;
            let out_state = self.execute_action(*in_state, *action);

            if goal_reached(&out_state) { return Outcome::Goal(out_state); }

            // Hm. This should probably only return if everything in the queue reaches the limit?
            // Maybe that's already the case because of the way it is; everything beyond would _also_
            // reach the limit?
            if limit_reached(&out_state) { return Outcome::Limit(out_state); }

            visited.insert(step);

            let possible_next = self.available_actions(&out_state);

            possible_next
                .iter()
                .for_each(|a| {
                    queue.push_back((out_state, *a))
                });
        }
    }

}

#[cfg(test)]
mod tests {
    use crate::*;

    const EXAMPLE_BLUEPRINT_1: Blueprint = Blueprint {
        ore_robot: BOM { ore: 4, clay: 0, obsidian: 0 },
        clay_robot: BOM { ore: 2, clay: 0, obsidian: 0 },
        obsidian_robot: BOM { ore: 3, clay: 14, obsidian: 0 },
        geode_robot: BOM { ore: 2, clay: 0, obsidian: 7 },
    };

    const EXAMPLE_BLUEPRINT_2: Blueprint = Blueprint {
        ore_robot: BOM { ore: 2, clay: 0, obsidian: 0 },
        clay_robot: BOM { ore: 3, clay: 0, obsidian: 0 },
        obsidian_robot: BOM { ore: 3, clay: 8, obsidian: 0 },
        geode_robot: BOM { ore: 3, clay: 0, obsidian: 12 },
    };

    #[test]
    fn test_blueprint_parse() {
        assert_eq!(
            Blueprint::parse(
                "Blueprint 1: Each ore robot costs 4 ore. Each clay robot costs 4 ore. Each obsidian robot costs 4 ore and 5 clay. Each geode robot costs 3 ore and 15 obsidian.",
            ),
            Blueprint {
                ore_robot: BOM { ore: 4, clay: 0, obsidian: 0 },
                clay_robot: BOM { ore: 4, clay: 0, obsidian: 0 },
                obsidian_robot: BOM { ore: 4, clay: 5, obsidian: 0 },
                geode_robot: BOM { ore: 3, clay: 0, obsidian: 15 },
            }
        )
    }

    #[test]
    fn test_build_first_clay_robot() {
        let bp = EXAMPLE_BLUEPRINT_1;

        let clay_robot_state = bp.work_to_first_clay_robot(INIT_STATE).unwrap();

        assert_eq!(
            clay_robot_state,
            (
                3,
                (
                    (1, 0, 0, 0),
                    (1, 1, 0, 0),
                ),
            )
        )
    }

    #[test]
    fn test_max_geodes() {
        let bp = EXAMPLE_BLUEPRINT_1;

        assert_eq!(
            bp.max_number_of_geodes_gathered(),
            24
        );
    }
}
