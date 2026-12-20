# Liquid reactor in IC2MA

1. Place the Nuclear Reactor at the center with a Reactor Chamber on each of its six faces. Enclose it in a complete **5 × 5 × 5** shell, with Reactor Pressure Vessel blocks on the outside. Replace shell blocks with a Reactor Access Hatch, a Reactor Redstone Port, and the Reactor Fluid Ports you need. Place these on the flat walls so you can reach them from outside.
2. Use the Canning Machine in Fluid Enrich mode to make Coolant from lapis dust and water. Distilled water needs one dust per bucket; ordinary water needs eight. Fill the reactor through a Fluid Port or the container slots in the reactor screen. Install the fuel and heat vents through the hatch. Apply redstone to the Redstone Port only once the coolant and heat-removal lines are ready.
3. Move **Hot Coolant** from the reactor to a **Liquid Heat Exchanger**. Fit at least two Heat Conductors per exchanger at the default settings (up to ten), and return its **Coolant** output to the reactor. Use pipes, or place the exchanger against a Fluid Port: the port's Fluid Ejector Upgrade sends the hot coolant to the exchanger and the exchanger's Fluid Ejector Upgrade returns the cold coolant. Point the exchanger's heat-output face at the machine that uses the heat.
4. For the simplest EU path, place a **Stirling Generator** against the exchanger with their heat faces touching; connect EU storage to another face of the generator. The reactor in liquid mode does not produce EU on its own.

The reactor core must be ticking and every chunk occupied by the casing must be loaded. A fluid port does not require chunks beyond the vessel to be loaded. Keep the port's redstone source and any neighboring fluid machinery loaded as well; the reactor does not force-load chunks.

## Two-stage steam option

Use two fully fitted heat exchangers to supply **200 HU/t** to a Steam Generator. Supply distilled water and set the Steam Generator to **220 bar** and **1 mB/t**. Put a Steam Kinetic Generator next to it, another Steam Kinetic Generator next to the first, and a Condenser next to the second. Install a Steam Turbine in each stage. Face each Steam Kinetic Generator's output toward its own Kinetic Generator, and connect your EU storage to a free output face on each Kinetic Generator.

Pipes must return **Distilled Water** from both the second turbine and the Condenser to the Steam Generator. This water circuit is separate from the coolant circuit; return the cold coolant from both heat exchangers to the reactor as well.
