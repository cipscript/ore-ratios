# Ore Ratios

Hover ores in your inventory or bank to see smelting recipes, coal-per-bar
ratios, and optimal trip splits, no more alt-tabbing to the wiki. With compatibilities for Blast Furnace, coal bag and smithing cape.

![Hovering mithril ore in the bank](screenshot.png)

## What it shows

**Hovering an ore** (e.g. iron):

```
Iron bar: 1 iron (50% w/o Ring of forging)
Trip: 28 iron = 28 bars (28/28)
Steel bar: 1 iron + 2 coal
Trip: 9 iron + 18 coal = 9 bars (27/28)
Bank: 10 trips | 84 bars (6 iron, 32 coal left)
```

Ores that feed multiple recipes (copper → bronze + cupronickel, iron → iron +
steel) show every recipe stacked.

**Hovering coal:**

```
Coal per bar: Steel 1:2 | Lovak 1:2 | Mith 1:4 | Addy 1:6 | Rune 1:8
Coal needed for all ore: 300 (100 short)
Bank (all coal to one type):
Steel: 5 trips | 84 bars (6 iron, 32 coal left)
```

Shows all recipes and coal needed to smelt all ores in bank into bars. 
Bank lines use your real banked quantities and show how many bars you can smelt, 
how many inventory trips that takes, and what's left over. 

## Bank overlay

Enable **Bank overlay** in the config to get a sidebar panel where you pick a
recipe and per-trip Blast Furnace / coal bag overrides. While enabled, the
recipe's ores and coal in your bank are marked with the number you still need
to withdraw for one trip, counting down live as you withdraw.

## Recipes covered

Bronze, blurite, iron, silver, lead, steel, gold, lovakite, mithril,
cupronickel, adamantite, and runite. Includes the Sailing-era lead and nickel ores.

## Config

| Option | Effect |
|---|---|
| Show in bank | Tooltips on items inside the bank interface (inventory-side panel always works) |
| Show bars per trip | The optimal 28-slot split line |
| Blast Furnace mode | Halves coal per bar (rounded up) everywhere |
| Coal bag | Trip math assumes a full coal bag in 1 slot: None / 27 coal / 36 with Smithing cape |
| Show bank totals | The banked-quantity math on both hovers |
| Bank overlay | The withdraw-counter sidebar and bank sprite markers |
