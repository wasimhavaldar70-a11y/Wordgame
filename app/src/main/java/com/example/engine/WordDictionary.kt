package com.example.engine

/**
 * Curated, verified dictionary spanning all 20 Word Hunt categories.
 * Every word is strictly A-Z uppercase, real English vocabulary, with definitions & fun facts.
 */
object WordDictionary {

    private fun w(
        text: String,
        cat: WordCategory,
        diff: DifficultyLevel,
        def: String,
        fact: String
    ): WordEntry = WordEntry(
        id = "${cat.id}_${text.lowercase()}",
        text = text.uppercase(),
        category = cat,
        difficulty = diff,
        language = LanguageCode.EN,
        definition = def,
        educationalFact = fact
    )

    val allWords: List<WordEntry> = listOf(
        // 1. NATURE
        w("SUN", WordCategory.NATURE, DifficultyLevel.BEGINNER, "The star at the center of our solar system.", "Light from the Sun takes about 8 minutes to reach Earth."),
        w("TREE", WordCategory.NATURE, DifficultyLevel.BEGINNER, "A tall woody plant with branches and leaves.", "A single mature tree can absorb up to 48 pounds of carbon dioxide per year."),
        w("LEAF", WordCategory.NATURE, DifficultyLevel.BEGINNER, "The flat green organ of a plant.", "Leaves convert sunlight into food through photosynthesis."),
        w("RAIN", WordCategory.NATURE, DifficultyLevel.BEGINNER, "Water falling in drops from clouds.", "Raindrops are shaped more like tiny hamburger buns than teardrops."),
        w("WIND", WordCategory.NATURE, DifficultyLevel.BEGINNER, "The natural movement of air.", "Wind is created by differences in atmospheric pressure."),
        w("RIVER", WordCategory.NATURE, DifficultyLevel.EASY, "A large natural stream of flowing water.", "The Nile and Amazon are the two longest rivers on Earth."),
        w("CLOUD", WordCategory.NATURE, DifficultyLevel.EASY, "A visible mass of water droplets in the sky.", "An average cumulus cloud weighs about 1.1 million pounds."),
        w("STONE", WordCategory.NATURE, DifficultyLevel.EASY, "Hard solid nonmetallic mineral matter.", "Pumice is a volcanic stone light enough to float on water."),
        w("BLOOM", WordCategory.NATURE, DifficultyLevel.EASY, "A flower or the state of flowering.", "Some desert flowers wait years for rain before blooming."),
        w("FOREST", WordCategory.NATURE, DifficultyLevel.NORMAL, "A large area covered chiefly with trees.", "Forests cover roughly 31% of the world's land surface."),
        w("VALLEY", WordCategory.NATURE, DifficultyLevel.NORMAL, "A low area of land between hills or mountains.", "Most valleys are carved over millennia by rivers or glaciers."),
        w("MEADOW", WordCategory.NATURE, DifficultyLevel.NORMAL, "A field of grass and wildflowers.", "Wildflower meadows provide vital nectar for bees and butterflies."),
        w("CANYON", WordCategory.NATURE, DifficultyLevel.NORMAL, "A deep gorge carved by a river.", "The Grand Canyon exposes nearly two billion years of Earth's geology."),
        w("GLACIER", WordCategory.NATURE, DifficultyLevel.HARD, "A slowly moving mass of dense ice.", "Glaciers hold about 69% of the world's fresh water."),
        w("VOLCANO", WordCategory.NATURE, DifficultyLevel.HARD, "A mountain opening through which lava erupts.", "Over 75% of Earth's active volcanoes sit in the Pacific Ring of Fire."),
        w("RAINBOW", WordCategory.NATURE, DifficultyLevel.HARD, "An arc of colors formed by sunlight in rain.", "A rainbow is actually a full circle when viewed from high above."),
        w("WATERFALL", WordCategory.NATURE, DifficultyLevel.EXPERT, "A cascade of water falling from a height.", "Angel Falls in Venezuela plunges nearly a kilometer straight down."),
        w("AURORA", WordCategory.NATURE, DifficultyLevel.EXPERT, "Natural light display in polar skies.", "Auroras happen when solar wind particles collide with Earth's magnetic field."),
        w("MONSOON", WordCategory.NATURE, DifficultyLevel.EXPERT, "A seasonal prevailing wind bringing heavy rain.", "Monsoon rains support agriculture for billions of people in Asia."),
        w("ECOSYSTEM", WordCategory.NATURE, DifficultyLevel.LEGENDARY, "A community of interacting organisms and environment.", "Coral reefs cover under 1% of the ocean floor yet house 25% of marine life."),
        w("HORIZON", WordCategory.NATURE, DifficultyLevel.NORMAL, "The line where Earth's surface meets the sky.", "At sea level, the horizon is roughly 5 kilometers away."),
        w("CORAL", WordCategory.NATURE, DifficultyLevel.EASY, "Marine invertebrates forming colorful reefs.", "Corals are animals, not plants, closely related to jellyfish."),

        // 2. ANIMALS
        w("CAT", WordCategory.ANIMALS, DifficultyLevel.BEGINNER, "A small domesticated feline.", "Cats can rotate their ears 180 degrees independently."),
        w("DOG", WordCategory.ANIMALS, DifficultyLevel.BEGINNER, "A loyal domesticated canine.", "A dog's nose print is as unique as a human fingerprint."),
        w("OWL", WordCategory.ANIMALS, DifficultyLevel.BEGINNER, "A nocturnal bird of prey.", "Owls can turn their heads up to 270 degrees."),
        w("FOX", WordCategory.ANIMALS, DifficultyLevel.BEGINNER, "A clever bushy-tailed wild canine.", "Foxes use Earth's magnetic field to pounce on prey."),
        w("BEAR", WordCategory.ANIMALS, DifficultyLevel.BEGINNER, "A large heavy omnivorous mammal.", "Polar bears actually have black skin beneath translucent fur."),
        w("LION", WordCategory.ANIMALS, DifficultyLevel.BEGINNER, "A large social wild cat.", "A lion's roar can be heard up to 8 kilometers away."),
        w("WOLF", WordCategory.ANIMALS, DifficultyLevel.EASY, "A wild pack-hunting canine.", "Wolves communicate across miles with distinctive howls."),
        w("TIGER", WordCategory.ANIMALS, DifficultyLevel.EASY, "The largest striped big cat.", "No two tigers have the exact same stripe pattern."),
        w("ZEBRA", WordCategory.ANIMALS, DifficultyLevel.EASY, "An African equine with bold stripes.", "Zebra stripes help deter biting flies and confuse predators."),
        w("PANDA", WordCategory.ANIMALS, DifficultyLevel.EASY, "A black-and-white bamboo-eating bear.", "Giant pandas spend up to 12 hours a day munching bamboo."),
        w("KOALA", WordCategory.ANIMALS, DifficultyLevel.EASY, "An Australian tree-dwelling marsupial.", "Koalas sleep up to 20 hours a day to conserve energy."),
        w("DOLPHIN", WordCategory.ANIMALS, DifficultyLevel.NORMAL, "An intelligent marine mammal.", "Dolphins give each other unique signature whistles like names."),
        w("PENGUIN", WordCategory.ANIMALS, DifficultyLevel.NORMAL, "A flightless aquatic bird.", "Emperor penguins can dive deeper than 500 meters underwater."),
        w("GIRAFFE", WordCategory.ANIMALS, DifficultyLevel.NORMAL, "The tallest living land animal.", "A giraffe's neck has the exact same seven vertebrae as a human's."),
        w("CHEETAH", WordCategory.ANIMALS, DifficultyLevel.NORMAL, "The fastest land mammal on Earth.", "Cheetahs can accelerate from 0 to 100 km/h in about 3 seconds."),
        w("OCTOPUS", WordCategory.ANIMALS, DifficultyLevel.HARD, "An eight-armed cephalopod.", "Octopuses have three hearts, blue blood, and nine brains."),
        w("PANTHER", WordCategory.ANIMALS, DifficultyLevel.HARD, "A melanistic big cat.", "Black panthers actually have faint hidden spots visible in bright light."),
        w("FALCON", WordCategory.ANIMALS, DifficultyLevel.NORMAL, "A swift bird of prey.", "The peregrine falcon dives at speeds over 320 km/h."),
        w("CHAMELEON", WordCategory.ANIMALS, DifficultyLevel.EXPERT, "A color-shifting lizard with rotating eyes.", "Chameleons shift colors mainly to regulate temperature and communicate."),
        w("FLAMINGO", WordCategory.ANIMALS, DifficultyLevel.HARD, "A tall pink wading bird.", "Flamingos turn pink from carotenoids in the shrimp and algae they eat."),
        w("NARWHAL", WordCategory.ANIMALS, DifficultyLevel.EXPERT, "An Arctic whale with a spiral tusk.", "A narwhal's tusk is actually an elongated sensitive tooth."),
        w("PLATYPUS", WordCategory.ANIMALS, DifficultyLevel.LEGENDARY, "A duck-billed egg-laying mammal.", "Platypuses glow blue-green under ultraviolet light."),

        // 3. FRUITS
        w("FIG", WordCategory.FRUITS, DifficultyLevel.BEGINNER, "A sweet soft pear-shaped fruit.", "Figs are inverted flowers blooming inside a pod."),
        w("PEAR", WordCategory.FRUITS, DifficultyLevel.BEGINNER, "A sweet bell-shaped orchard fruit.", "Pears ripen from the inside out after being picked."),
        w("PLUM", WordCategory.FRUITS, DifficultyLevel.BEGINNER, "A juicy stone fruit with smooth skin.", "Dried plums are known as prunes."),
        w("KIWI", WordCategory.FRUITS, DifficultyLevel.BEGINNER, "A fuzzy brown fruit with bright green flesh.", "One kiwi packs more vitamin C than an orange."),
        w("APPLE", WordCategory.FRUITS, DifficultyLevel.EASY, "A crisp orchard fruit.", "Apples float in water because they are 25% air."),
        w("MANGO", WordCategory.FRUITS, DifficultyLevel.EASY, "A tropical sweet golden stone fruit.", "Mangoes are related to cashews and pistachios."),
        w("GRAPE", WordCategory.FRUITS, DifficultyLevel.EASY, "A small berry growing in clusters.", "Over 8,000 grape varieties exist around the world."),
        w("PEACH", WordCategory.FRUITS, DifficultyLevel.EASY, "A velvety sweet summer stone fruit.", "Peaches originated in ancient China over 4,000 years ago."),
        w("LEMON", WordCategory.FRUITS, DifficultyLevel.EASY, "A tart yellow citrus fruit.", "Lemons contain natural citric acid used for cooking and cleaning."),
        w("BANANA", WordCategory.FRUITS, DifficultyLevel.NORMAL, "A curved yellow tropical berry.", "Botanically speaking, bananas are berries while strawberries are not."),
        w("CHERRY", WordCategory.FRUITS, DifficultyLevel.NORMAL, "A small red juicy stone fruit.", "A single cherry tree can produce over 7,000 cherries in a season."),
        w("PAPAYA", WordCategory.FRUITS, DifficultyLevel.NORMAL, "A sweet orange tropical fruit.", "Papaya contains papain, an enzyme that aids digestion."),
        w("ORANGE", WordCategory.FRUITS, DifficultyLevel.NORMAL, "A bright sweet citrus fruit.", "The color orange was named after the fruit, not the other way around."),
        w("APRICOT", WordCategory.FRUITS, DifficultyLevel.HARD, "A golden velvety stone fruit.", "Apricots are rich in beta-carotene for healthy vision."),
        w("AVOCADO", WordCategory.FRUITS, DifficultyLevel.HARD, "A creamy nutrient-rich single-seed berry.", "Avocados never ripen on the tree; they ripen only after harvest."),
        w("PINEAPPLE", WordCategory.FRUITS, DifficultyLevel.EXPERT, "A spiky tropical fruit with sweet yellow flesh.", "A single pineapple takes nearly two years to grow."),
        w("BLUEBERRY", WordCategory.FRUITS, DifficultyLevel.EXPERT, "A small indigo antioxidant berry.", "Blueberries are one of the only truly blue natural foods."),
        w("POMEGRANATE", WordCategory.FRUITS, DifficultyLevel.LEGENDARY, "A ruby-seeded ancient fruit.", "A single pomegranate can hold over 600 juicy arils."),

        // 4. VEGETABLES
        w("PEA", WordCategory.VEGETABLES, DifficultyLevel.BEGINNER, "A small round green seed in a pod.", "Gregor Mendel discovered genetics by studying pea plants."),
        w("CORN", WordCategory.VEGETABLES, DifficultyLevel.BEGINNER, "A tall cereal plant with golden kernels.", "An ear of corn almost always has an even number of rows."),
        w("BEET", WordCategory.VEGETABLES, DifficultyLevel.BEGINNER, "A deep red earthy root vegetable.", "Beet juice has been used as a natural crimson dye for centuries."),
        w("KALE", WordCategory.VEGETABLES, DifficultyLevel.BEGINNER, "A hardy leafy green brassica.", "Kale actually tastes sweeter after a light autumn frost."),
        w("ONION", WordCategory.VEGETABLES, DifficultyLevel.EASY, "A layered pungent bulb vegetable.", "Chilling an onion before slicing reduces the tear-inducing vapors."),
        w("CARROT", WordCategory.VEGETABLES, DifficultyLevel.NORMAL, "A crunchy orange taproot.", "Wild carrots were originally purple and yellow before orange varieties were bred."),
        w("TOMATO", WordCategory.VEGETABLES, DifficultyLevel.NORMAL, "A juicy red culinary vegetable.", "Tomatoes are botanically fruits and relatives of potatoes."),
        w("POTATO", WordCategory.VEGETABLES, DifficultyLevel.NORMAL, "A starchy underground tuber.", "Potatoes were the first vegetable ever grown in outer space."),
        w("CELERY", WordCategory.VEGETABLES, DifficultyLevel.NORMAL, "A crisp fibrous green stalk.", "Celery is roughly 95% water."),
        w("SPINACH", WordCategory.VEGETABLES, DifficultyLevel.HARD, "A nutrient-packed leafy green.", "Spinach is rich in iron, folate, and vitamin K."),
        w("PUMPKIN", WordCategory.VEGETABLES, DifficultyLevel.HARD, "A large ribbed orange winter squash.", "Giant competition pumpkins can weigh over 1,200 kilograms."),
        w("BROCCOLI", WordCategory.VEGETABLES, DifficultyLevel.EXPERT, "A tree-like green flowering vegetable.", "Broccoli florets are actually unopened flower buds."),
        w("CUCUMBER", WordCategory.VEGETABLES, DifficultyLevel.EXPERT, "A cool crisp green gourd.", "The inside of a cucumber can be 10 degrees cooler than the outside air."),
        w("ARTICHOKE", WordCategory.VEGETABLES, DifficultyLevel.LEGENDARY, "An edible Mediterranean flower bud.", "If left unpicked, an artichoke blossoms into a vibrant purple flower."),

        // 5. COUNTRIES
        w("PERU", WordCategory.COUNTRIES, DifficultyLevel.BEGINNER, "South American home of Machu Picchu.", "Peru hosts over 3,000 varieties of native potatoes."),
        w("INDIA", WordCategory.COUNTRIES, DifficultyLevel.EASY, "Vibrant South Asian nation.", "Chess, yoga, and the numeral zero all originated in India."),
        w("JAPAN", WordCategory.COUNTRIES, DifficultyLevel.EASY, "Island nation known as the Land of the Rising Sun.", "Japan consists of more than 14,000 islands."),
        w("EGYPT", WordCategory.COUNTRIES, DifficultyLevel.EASY, "Ancient civilization along the Nile.", "The Great Pyramid of Giza stood as the tallest structure for 3,800 years."),
        w("ITALY", WordCategory.COUNTRIES, DifficultyLevel.EASY, "Boot-shaped Mediterranean peninsula.", "Italy holds more UNESCO World Heritage sites than any other country."),
        w("SPAIN", WordCategory.COUNTRIES, DifficultyLevel.EASY, "Iberian nation of art and flamenco.", "Spain is the world's largest producer of olive oil."),
        w("KENYA", WordCategory.COUNTRIES, DifficultyLevel.EASY, "East African safari heartland.", "Kenya's Great Rift Valley is visible from space."),
        w("BRAZIL", WordCategory.COUNTRIES, DifficultyLevel.NORMAL, "South America's largest nation.", "Brazil is home to roughly 60% of the Amazon rainforest."),
        w("CANADA", WordCategory.COUNTRIES, DifficultyLevel.NORMAL, "Vast northern country of lakes and forests.", "Canada has more lakes than the rest of the world combined."),
        w("FRANCE", WordCategory.COUNTRIES, DifficultyLevel.NORMAL, "European hub of cuisine and culture.", "France spans twelve time zones thanks to its overseas territories."),
        w("GREECE", WordCategory.COUNTRIES, DifficultyLevel.NORMAL, "Birthplace of democracy and the Olympics.", "Greece has over 13,000 kilometers of coastline."),
        w("MEXICO", WordCategory.COUNTRIES, DifficultyLevel.NORMAL, "North American cradle of Mayan and Aztec heritage.", "Chocolate was first cultivated in Mesoamerica over 3,500 years ago."),
        w("NORWAY", WordCategory.COUNTRIES, DifficultyLevel.NORMAL, "Nordic land of dramatic fjords.", "In northern Norway, the Midnight Sun shines continuously in summer."),
        w("ICELAND", WordCategory.COUNTRIES, DifficultyLevel.HARD, "Volcanic island of glaciers and geysers.", "Iceland runs nearly 100% on geothermal and hydroelectric energy."),
        w("MOROCCO", WordCategory.COUNTRIES, DifficultyLevel.HARD, "North African jewel of markets and dunes.", "Morocco is home to Al-Qarawiyyin, the oldest continually operating university."),
        w("AUSTRALIA", WordCategory.COUNTRIES, DifficultyLevel.EXPERT, "Island continent of unique wildlife.", "Australia is wider than the Moon's diameter."),
        w("PORTUGAL", WordCategory.COUNTRIES, DifficultyLevel.EXPERT, "Atlantic seafaring nation.", "Portugal is the world's top producer of natural cork."),
        w("SWITZERLAND", WordCategory.COUNTRIES, DifficultyLevel.LEGENDARY, "Alpine nation of peaks and watches.", "Switzerland has four official national languages."),

        // 6. CITIES
        w("ROME", WordCategory.CITIES, DifficultyLevel.BEGINNER, "The Eternal City of Italy.", "Rome has a sovereign nation, Vatican City, right inside it."),
        w("OSLO", WordCategory.CITIES, DifficultyLevel.BEGINNER, "The forested coastal capital of Norway.", "The Nobel Peace Prize is awarded in Oslo each year."),
        w("LIMA", WordCategory.CITIES, DifficultyLevel.BEGINNER, "Coastal capital of Peru.", "Lima is celebrated globally as a culinary capital."),
        w("PARIS", WordCategory.CITIES, DifficultyLevel.EASY, "The City of Light on the Seine.", "The Eiffel Tower grows up to 15 cm taller in summer heat."),
        w("TOKYO", WordCategory.CITIES, DifficultyLevel.EASY, "Japan's bustling neon metropolis.", "Tokyo's Shibuya Crossing sees up to 3,000 pedestrians per green light."),
        w("CAIRO", WordCategory.CITIES, DifficultyLevel.EASY, "Egypt's historic capital near Giza.", "Cairo's name translates to 'The Victorious'."),
        w("DELHI", WordCategory.CITIES, DifficultyLevel.EASY, "Historic capital territory of India.", "Delhi has been continuously inhabited for over 2,500 years."),
        w("LONDON", WordCategory.CITIES, DifficultyLevel.NORMAL, "UK capital spanning the River Thames.", "London's Underground is the oldest metro railway in the world."),
        w("SYDNEY", WordCategory.CITIES, DifficultyLevel.NORMAL, "Harbor metropolis of Australia.", "Sydney Opera House's roof is covered in over one million tiles."),
        w("MUMBAI", WordCategory.CITIES, DifficultyLevel.NORMAL, "India's coastal financial and cinema hub.", "Mumbai was originally built across seven islands."),
        w("PRAGUE", WordCategory.CITIES, DifficultyLevel.NORMAL, "City of a Hundred Spires in Czechia.", "Prague's Astronomical Clock has been ticking since 1410."),
        w("VIENNA", WordCategory.CITIES, DifficultyLevel.NORMAL, "Austria's imperial capital of music.", "Mozart, Beethoven, and Haydn all composed masterpieces in Vienna."),
        w("KYOTO", WordCategory.CITIES, DifficultyLevel.EASY, "Japan's cultural city of shrines.", "Kyoto is home to over 1,600 Buddhist temples."),
        w("ISTANBUL", WordCategory.CITIES, DifficultyLevel.EXPERT, "Transcontinental jewel on the Bosphorus.", "Istanbul is the only major city straddling both Europe and Asia."),
        w("VENICE", WordCategory.CITIES, DifficultyLevel.NORMAL, "Italian lagoon city of canals.", "Venice is built on 118 small islands linked by over 400 bridges."),
        w("SINGAPORE", WordCategory.CITIES, DifficultyLevel.EXPERT, "Garden city-state in Southeast Asia.", "Singapore features the world's tallest indoor waterfall."),

        // 7. SPORTS
        w("GOLF", WordCategory.SPORTS, DifficultyLevel.BEGINNER, "A precision club-and-ball course sport.", "Golf is one of the only sports ever played on the Moon."),
        w("JUDO", WordCategory.SPORTS, DifficultyLevel.BEGINNER, "A Japanese martial art of throws and balance.", "Judo translates literally to 'the gentle way'."),
        w("SURF", WordCategory.SPORTS, DifficultyLevel.BEGINNER, "Riding ocean waves on a board.", "Ancient Polynesians practiced surfing over 1,000 years ago."),
        w("CHESS", WordCategory.SPORTS, DifficultyLevel.EASY, "Strategic board game of kings.", "There are more possible chess games than atoms in the observable universe."),
        w("RUGBY", WordCategory.SPORTS, DifficultyLevel.EASY, "A dynamic oval-ball team sport.", "Rugby originated at Rugby School in England in 1823."),
        w("SOCCER", WordCategory.SPORTS, DifficultyLevel.NORMAL, "The world's most popular team sport.", "Over 3.5 billion fans tune in for the World Cup."),
        w("TENNIS", WordCategory.SPORTS, DifficultyLevel.NORMAL, "A fast-paced racket sport.", "Modern tennis balls are optic yellow so they pop on television."),
        w("HOCKEY", WordCategory.SPORTS, DifficultyLevel.NORMAL, "Fast-paced stick-and-puck or ball sport.", "Ice hockey pucks are frozen before games to reduce bouncing."),
        w("CRICKET", WordCategory.SPORTS, DifficultyLevel.HARD, "A bat-and-ball sport beloved worldwide.", "The longest recorded cricket match lasted nine days."),
        w("ARCHERY", WordCategory.SPORTS, DifficultyLevel.HARD, "The art of shooting arrows with a bow.", "Olympic archers hit a 12-cm bullseye from 70 meters away."),
        w("CYCLING", WordCategory.SPORTS, DifficultyLevel.HARD, "Racing or riding bicycles.", "A cyclist converts food energy into motion more efficiently than almost any machine."),
        w("FENCING", WordCategory.SPORTS, DifficultyLevel.HARD, "Olympic swordplay of speed and reflexes.", "The tip of a fencing foil is one of the fastest-moving objects in sports."),
        w("MARATHON", WordCategory.SPORTS, DifficultyLevel.EXPERT, "A 42.195 km long-distance footrace.", "Named after the legendary run from Marathon to Athens in 490 BCE."),
        w("BADMINTON", WordCategory.SPORTS, DifficultyLevel.LEGENDARY, "High-speed shuttlecock racket sport.", "A smashed shuttlecock can exceed 490 km/h—faster than a Formula 1 car."),

        // 8. TECHNOLOGY
        w("APP", WordCategory.TECHNOLOGY, DifficultyLevel.BEGINNER, "A software program built for users.", "Billions of mobile apps are downloaded every week worldwide."),
        w("CODE", WordCategory.TECHNOLOGY, DifficultyLevel.BEGINNER, "Instructions written for a computer.", "Ada Lovelace wrote the first computer algorithm in 1843."),
        w("CHIP", WordCategory.TECHNOLOGY, DifficultyLevel.BEGINNER, "A tiny silicon integrated circuit.", "Modern microchips pack tens of billions of transistors onto a fingernail."),
        w("BYTE", WordCategory.TECHNOLOGY, DifficultyLevel.BEGINNER, "A unit of eight binary bits.", "One byte can represent 256 distinct values."),
        w("DATA", WordCategory.TECHNOLOGY, DifficultyLevel.BEGINNER, "Information processed or stored digitally.", "Humanity generates quintillions of bytes of data every single day."),
        w("PIXEL", WordCategory.TECHNOLOGY, DifficultyLevel.EASY, "The smallest colored dot on a screen.", "Pixel is short for 'picture element'."),
        w("ROBOT", WordCategory.TECHNOLOGY, DifficultyLevel.EASY, "A programmable automated machine.", "The word robot came from a 1920 Czech play meaning 'forced labor'."),
        w("LASER", WordCategory.TECHNOLOGY, DifficultyLevel.EASY, "A focused beam of coherent light.", "LASER is an acronym for Light Amplification by Stimulated Emission of Radiation."),
        w("CLOUD", WordCategory.TECHNOLOGY, DifficultyLevel.EASY, "On-demand remote servers over the internet.", "Undersea fiber-optic cables carry over 95% of global internet traffic."),
        w("SERVER", WordCategory.TECHNOLOGY, DifficultyLevel.NORMAL, "A computer delivering services over a network.", "Data centers use advanced liquid cooling to keep servers running smoothly."),
        w("SENSOR", WordCategory.TECHNOLOGY, DifficultyLevel.NORMAL, "A device detecting physical changes.", "Modern smartphones pack over a dozen tiny MEMS sensors inside."),
        w("QUANTUM", WordCategory.TECHNOLOGY, DifficultyLevel.HARD, "Computing harnessing subatomic states.", "Quantum qubits can represent 0 and 1 simultaneously via superposition."),
        w("NETWORK", WordCategory.TECHNOLOGY, DifficultyLevel.HARD, "Interconnected computing devices.", "The first ARPANET message in 1969 was just 'LO' before the system crashed."),
        w("CIRCUIT", WordCategory.TECHNOLOGY, DifficultyLevel.HARD, "A closed path carrying electric current.", "Printed circuit boards layer copper pathways thinner than a hair."),
        w("ALGORITHM", WordCategory.TECHNOLOGY, DifficultyLevel.LEGENDARY, "A step-by-step procedure for solving a problem.", "Named after the 9th-century Persian mathematician Al-Khwarizmi."),
        w("ENCRYPTION", WordCategory.TECHNOLOGY, DifficultyLevel.LEGENDARY, "Scrambling data to protect privacy.", "Modern cryptography secures online banking with giant prime numbers."),

        // 9. SCIENCE
        w("ATOM", WordCategory.SCIENCE, DifficultyLevel.BEGINNER, "The basic building block of matter.", "Atoms are over 99.9999% empty space."),
        w("CELL", WordCategory.SCIENCE, DifficultyLevel.BEGINNER, "The smallest structural unit of life.", "The human body contains roughly 37 trillion cells."),
        w("GENE", WordCategory.SCIENCE, DifficultyLevel.BEGINNER, "A unit of heredity encoded in DNA.", "Humans share about 60% of their DNA with bananas."),
        w("WAVE", WordCategory.SCIENCE, DifficultyLevel.BEGINNER, "A disturbance transferring energy.", "Sound waves cannot travel through the vacuum of space."),
        w("PRISM", WordCategory.SCIENCE, DifficultyLevel.EASY, "Glass that splits white light into colors.", "Isaac Newton used a glass prism to prove white light holds every color."),
        w("MAGNET", WordCategory.SCIENCE, DifficultyLevel.NORMAL, "An object producing a magnetic field.", "Earth itself acts like a gigantic bar magnet protecting us from solar radiation."),
        w("ENERGY", WordCategory.SCIENCE, DifficultyLevel.NORMAL, "The capacity to do work.", "Energy can never be created or destroyed—only transformed."),
        w("OXYGEN", WordCategory.SCIENCE, DifficultyLevel.NORMAL, "Life-sustaining atmospheric gas.", "Liquid oxygen has a striking pale sky-blue color."),
        w("CARBON", WordCategory.SCIENCE, DifficultyLevel.NORMAL, "Versatile element behind life and diamonds.", "Both soft pencil graphite and ultra-hard diamonds are pure carbon."),
        w("GRAVITY", WordCategory.SCIENCE, DifficultyLevel.HARD, "The attractive force between masses.", "Gravity on the Moon is only about one-sixth as strong as on Earth."),
        w("CRYSTAL", WordCategory.SCIENCE, DifficultyLevel.HARD, "A solid with orderly repeating atoms.", "Every snowflake is an intricate six-sided ice crystal."),
        w("ELEMENT", WordCategory.SCIENCE, DifficultyLevel.HARD, "A pure substance of one type of atom.", "There are 118 confirmed elements on the periodic table."),
        w("MOLECULE", WordCategory.SCIENCE, DifficultyLevel.EXPERT, "Two or more atoms bonded together.", "A single drop of water holds more than a sextillion water molecules."),
        w("SPECTRUM", WordCategory.SCIENCE, DifficultyLevel.EXPERT, "The full band of electromagnetic wavelengths.", "Visible light is just a tiny sliver of the electromagnetic spectrum."),
        w("CATALYST", WordCategory.SCIENCE, DifficultyLevel.EXPERT, "A substance that speeds up a chemical reaction.", "Enzymes in your body are biological catalysts working millions of times per second."),

        // 10. FOOD
        w("PIE", WordCategory.FOOD, DifficultyLevel.BEGINNER, "A baked dish with pastry crust.", "Ancient Egyptians baked the earliest honey-filled pies."),
        w("SOUP", WordCategory.FOOD, DifficultyLevel.BEGINNER, "A savory warm liquid dish.", "Evidence of boiling soup dates back over 20,000 years."),
        w("CAKE", WordCategory.FOOD, DifficultyLevel.BEGINNER, "A sweet baked celebratory treat.", "Birthday candles originated as an ancient Greek offering to Artemis."),
        w("TACO", WordCategory.FOOD, DifficultyLevel.BEGINNER, "A folded tortilla with tasty fillings.", "Tacos were originally enjoyed by Mexican silver miners in the 18th century."),
        w("PIZZA", WordCategory.FOOD, DifficultyLevel.EASY, "Flatbread topped with sauce and cheese.", "Margherita pizza was crafted in Naples in 1889 to mirror Italy's flag."),
        w("PASTA", WordCategory.FOOD, DifficultyLevel.EASY, "Italian wheat noodles in hundreds of shapes.", "There are over 350 traditional shapes of Italian pasta."),
        w("SUSHI", WordCategory.FOOD, DifficultyLevel.EASY, "Japanese seasoned rice delicacy.", "Sushi actually refers to the vinegared rice rather than raw fish."),
        w("CURRY", WordCategory.FOOD, DifficultyLevel.EASY, "A fragrant spiced savory dish.", "Spices like turmeric and cumin have been blended in India for 4,000 years."),
        w("BREAD", WordCategory.FOOD, DifficultyLevel.EASY, "Baked dough staple of civilizations.", "Sourdough fermentation uses wild natural yeast from the air."),
        w("HONEY", WordCategory.FOOD, DifficultyLevel.EASY, "Sweet golden nectar made by bees.", "Pure honey never spoils—edible jars were found in 3,000-year-old tombs."),
        w("WAFFLE", WordCategory.FOOD, DifficultyLevel.NORMAL, "A crisp gridded breakfast cake.", "Waffle pockets were engineered specifically to hold syrup and butter."),
        w("PRETZEL", WordCategory.FOOD, DifficultyLevel.HARD, "A twisted knot-shaped baked bread.", "The classic pretzel twist symbolizes folded arms of medieval monks."),
        w("PANCAKE", WordCategory.FOOD, DifficultyLevel.HARD, "A fluffy golden griddle cake.", "Almost every culture on Earth has its own beloved pancake recipe."),
        w("CROISSANT", WordCategory.FOOD, DifficultyLevel.EXPERT, "A flaky crescent-shaped laminated pastry.", "Traditional croissants contain dozens of micro-thin alternating butter and dough layers."),

        // 11. PROFESSIONS
        w("CHEF", WordCategory.PROFESSIONS, DifficultyLevel.BEGINNER, "A trained culinary master.", "The folds in a traditional chef's hat once represented 100 ways to cook an egg."),
        w("PILOT", WordCategory.PROFESSIONS, DifficultyLevel.EASY, "An aviator who flies aircraft.", "Commercial pilots train regularly in full-motion flight simulators."),
        w("NURSE", WordCategory.PROFESSIONS, DifficultyLevel.EASY, "A healthcare professional caring for patients.", "Florence Nightingale pioneered modern nursing and medical statistics."),
        w("JUDGE", WordCategory.PROFESSIONS, DifficultyLevel.EASY, "An official who presides in court.", "The scales of justice symbolize impartial weighing of evidence."),
        w("DOCTOR", WordCategory.PROFESSIONS, DifficultyLevel.NORMAL, "A licensed physician healing patients.", "The stethoscope was invented in 1816 from a rolled-up sheet of paper."),
        w("ARTIST", WordCategory.PROFESSIONS, DifficultyLevel.NORMAL, "A creator of visual or expressive art.", "Leonardo da Vinci combined painting, anatomy, and engineering."),
        w("BAKER", WordCategory.PROFESSIONS, DifficultyLevel.EASY, "An artisan crafting breads and pastries.", "A baker's dozen equals 13 to guarantee full weight."),
        w("WRITER", WordCategory.PROFESSIONS, DifficultyLevel.NORMAL, "An author crafting stories or books.", "Shakespeare invented over 1,700 everyday English words."),
        w("TEACHER", WordCategory.PROFESSIONS, DifficultyLevel.HARD, "An educator inspiring learners.", "Teaching someone else is proven to be one of the best ways to master a subject."),
        w("ENGINEER", WordCategory.PROFESSIONS, DifficultyLevel.EXPERT, "A builder designing systems and structures.", "The word engineer traces back to Latin 'ingenium', meaning cleverness."),
        w("ARCHITECT", WordCategory.PROFESSIONS, DifficultyLevel.LEGENDARY, "A designer of iconic buildings and spaces.", "Ancient Roman concrete actually grows stronger when exposed to seawater."),
        w("ASTRONAUT", WordCategory.PROFESSIONS, DifficultyLevel.LEGENDARY, "An explorer trained for spaceflight.", "Astronauts grow up to 5 cm taller while living in microgravity."),

        // 12. EDUCATION
        w("BOOK", WordCategory.EDUCATION, DifficultyLevel.BEGINNER, "A bound collection of written pages.", "The world's oldest surviving printed book is the Diamond Sutra from 868 CE."),
        w("QUIZ", WordCategory.EDUCATION, DifficultyLevel.BEGINNER, "A short test of knowledge.", "Quizzing yourself strengthens memory far better than rereading notes."),
        w("MATH", WordCategory.EDUCATION, DifficultyLevel.BEGINNER, "The universal science of numbers and patterns.", "Fibonacci numbers appear in sunflower spirals and seashells."),
        w("ATLAS", WordCategory.EDUCATION, DifficultyLevel.EASY, "A bound collection of geographical maps.", "Named after the Greek Titan Atlas who held up the heavens."),
        w("GLOBE", WordCategory.EDUCATION, DifficultyLevel.EASY, "A spherical scale model of Earth.", "The oldest surviving terrestrial globe was built in 1492."),
        w("ESSAY", WordCategory.EDUCATION, DifficultyLevel.EASY, "A short piece of analytical writing.", "Michel de Montaigne coined the term 'essay', meaning 'to try'."),
        w("STUDY", WordCategory.EDUCATION, DifficultyLevel.EASY, "Devoting time to learning a subject.", "Taking short breaks every 25 minutes boosts focus and recall."),
        w("SCHOOL", WordCategory.EDUCATION, DifficultyLevel.NORMAL, "A place dedicated to learning.", "The Greek word 'schole' originally meant leisure time for curiosity."),
        w("LIBRARY", WordCategory.EDUCATION, DifficultyLevel.HARD, "A curated treasure house of books.", "The ancient Library of Alexandria aimed to collect all human knowledge."),
        w("SCIENCE", WordCategory.EDUCATION, DifficultyLevel.HARD, "Systematic study of the natural world.", "The scientific method relies on testable predictions and evidence."),
        w("DIPLOMA", WordCategory.EDUCATION, DifficultyLevel.HARD, "A certificate honoring academic achievement.", "Diploma comes from Greek meaning 'folded paper'."),
        w("SCHOLAR", WordCategory.EDUCATION, DifficultyLevel.HARD, "A dedicated specialist in a field of study.", "Lifelong learning builds new neural pathways at every age."),

        // 13. SPACE
        w("STAR", WordCategory.SPACE, DifficultyLevel.BEGINNER, "A luminous sphere of burning plasma.", "There are more stars in the universe than grains of sand on Earth's beaches."),
        w("MOON", WordCategory.SPACE, DifficultyLevel.BEGINNER, "Earth's natural rocky satellite.", "The Moon drifts about 3.8 centimeters farther from Earth each year."),
        w("MARS", WordCategory.SPACE, DifficultyLevel.BEGINNER, "The rusty Red Planet.", "Mars hosts Olympus Mons, a volcano three times taller than Mount Everest."),
        w("ORBIT", WordCategory.SPACE, DifficultyLevel.EASY, "The curved path around a celestial body.", "The International Space Station orbits Earth 16 times every day."),
        w("COMET", WordCategory.SPACE, DifficultyLevel.EASY, "An icy solar-system traveler with a glowing tail.", "A comet's tail always points away from the Sun due to solar wind."),
        w("VENUS", WordCategory.SPACE, DifficultyLevel.EASY, "The hottest planet in our solar system.", "A single day on Venus is longer than its entire year."),
        w("SATURN", WordCategory.SPACE, DifficultyLevel.NORMAL, "Gas giant famed for its icy rings.", "Saturn is less dense than liquid water."),
        w("GALAXY", WordCategory.SPACE, DifficultyLevel.NORMAL, "A vast island of billions of stars.", "Our Milky Way galaxy holds between 100 and 400 billion stars."),
        w("NEBULA", WordCategory.SPACE, DifficultyLevel.NORMAL, "A giant glowing cosmic nursery of gas and dust.", "New stars and planets are born inside colorful nebulae."),
        w("METEOR", WordCategory.SPACE, DifficultyLevel.NORMAL, "A shooting star streaking through the sky.", "Most visible meteors are no bigger than a grain of sand."),
        w("PLANET", WordCategory.SPACE, DifficultyLevel.NORMAL, "A world orbiting a star.", "Astronomers have discovered over 5,500 exoplanets around other stars."),
        w("ECLIPSE", WordCategory.SPACE, DifficultyLevel.HARD, "When one celestial body shadows another.", "Total solar eclipses happen because the Sun is 400x bigger and 400x farther than the Moon."),
        w("PULSAR", WordCategory.SPACE, DifficultyLevel.HARD, "A rapidly spinning magnetized neutron star.", "Some pulsars spin over 700 times per second."),
        w("COSMOS", WordCategory.SPACE, DifficultyLevel.NORMAL, "The ordered universe as a whole.", "The observable universe stretches about 93 billion light-years across."),
        w("SUPERNOVA", WordCategory.SPACE, DifficultyLevel.LEGENDARY, "The brilliant explosion of a massive star.", "Heavy elements like gold and iron in your body were forged in supernovas."),
        w("ASTEROID", WordCategory.SPACE, DifficultyLevel.EXPERT, "A rocky remnant from the early solar system.", "Most asteroids orbit in a belt between Mars and Jupiter."),

        // 14. HISTORY
        w("KING", WordCategory.HISTORY, DifficultyLevel.BEGINNER, "A male sovereign ruler.", "Tutankhamun became pharaoh of Egypt at just nine years old."),
        w("TOMB", WordCategory.HISTORY, DifficultyLevel.BEGINNER, "An ancient burial monument.", "The Valley of the Kings holds over 60 royal Egyptian tombs."),
        w("CROWN", WordCategory.HISTORY, DifficultyLevel.EASY, "A royal ceremonial headpiece.", "Ancient crowns symbolized celestial authority and wisdom."),
        w("RELIC", WordCategory.HISTORY, DifficultyLevel.EASY, "An artifact surviving from the distant past.", "Archaeologists piece together entire civilizations from tiny pottery relics."),
        w("SPHINX", WordCategory.HISTORY, DifficultyLevel.NORMAL, "A mythical guardian with a lion's body.", "The Great Sphinx of Giza was carved from a single giant limestone ridge."),
        w("EMPIRE", WordCategory.HISTORY, DifficultyLevel.NORMAL, "A vast realm of united territories.", "The Silk Road connected ancient empires across Asia and Europe."),
        w("TEMPLE", WordCategory.HISTORY, DifficultyLevel.NORMAL, "A sacred ancient architectural sanctuary.", "Karnak Temple in Egypt took over 2,000 years of expansion to build."),
        w("SCROLL", WordCategory.HISTORY, DifficultyLevel.NORMAL, "A rolled manuscript of papyrus or parchment.", "Egyptians invented papyrus scrolls over 5,000 years ago."),
        w("KNIGHT", WordCategory.HISTORY, DifficultyLevel.NORMAL, "An armored medieval champion.", "Medieval tournament armor was articulated so knights could sprint and vault."),
        w("PYRAMID", WordCategory.HISTORY, DifficultyLevel.HARD, "A monumental triangular stone structure.", "The Great Pyramid consists of around 2.3 million stone blocks."),
        w("PHARAOH", WordCategory.HISTORY, DifficultyLevel.HARD, "A ruler of Ancient Egypt.", "Pharaoh originally meant 'Great House', referring to the royal palace."),
        w("DYNASTY", WordCategory.HISTORY, DifficultyLevel.HARD, "A succession of rulers from one family.", "Ancient Egypt spanned over 30 dynasties across 3,000 years."),
        w("OBELISK", WordCategory.HISTORY, DifficultyLevel.HARD, "A tall four-sided tapered stone pillar.", "Egyptian obelisks were carved from a single block of red granite."),
        w("PAPYRUS", WordCategory.HISTORY, DifficultyLevel.HARD, "An ancient writing material from river reeds.", "The English word 'paper' comes directly from papyrus."),

        // 15. HUMAN BODY
        w("EYE", WordCategory.HUMAN_BODY, DifficultyLevel.BEGINNER, "The organ of sight.", "Human eyes can distinguish roughly 10 million distinct colors."),
        w("EAR", WordCategory.HUMAN_BODY, DifficultyLevel.BEGINNER, "The organ of hearing and balance.", "The smallest bone in your body—the stapes—lives inside your ear."),
        w("BONE", WordCategory.HUMAN_BODY, DifficultyLevel.BEGINNER, "Rigid living tissue forming the skeleton.", "Ounce for ounce, human bone is stronger than steel."),
        w("SKIN", WordCategory.HUMAN_BODY, DifficultyLevel.BEGINNER, "The body's protective outer organ.", "Skin is the largest organ of the human body."),
        w("BRAIN", WordCategory.HUMAN_BODY, DifficultyLevel.EASY, "The command center of thought and memory.", "Your brain generates about 20 watts of power—enough to light a small bulb."),
        w("HEART", WordCategory.HUMAN_BODY, DifficultyLevel.EASY, "The tireless muscular pump of blood.", "Your heart beats around 100,000 times every single day."),
        w("LUNGS", WordCategory.HUMAN_BODY, DifficultyLevel.EASY, "Spongy organs powering respiration.", "If unfolded flat, your lungs' surface area would cover a tennis court."),
        w("NERVE", WordCategory.HUMAN_BODY, DifficultyLevel.EASY, "Fibers transmitting electrical signals.", "Nerve impulses zoom along axons at over 400 km/h."),
        w("MUSCLE", WordCategory.HUMAN_BODY, DifficultyLevel.NORMAL, "Fibrous tissue enabling movement.", "The jaw's masseter is the strongest muscle relative to its weight."),
        w("SKELETON", WordCategory.HUMAN_BODY, DifficultyLevel.EXPERT, "The bony framework supporting the body.", "Babies are born with around 300 bones that fuse into 206 by adulthood."),
        w("NEURON", WordCategory.HUMAN_BODY, DifficultyLevel.NORMAL, "An electrically excitable brain cell.", "Your brain contains roughly 86 billion interconnected neurons."),

        // 16. TRAVEL
        w("MAP", WordCategory.TRAVEL, DifficultyLevel.BEGINNER, "A visual guide to places and routes.", "Ancient sailors used star maps and astrolabes to cross oceans."),
        w("TRIP", WordCategory.TRAVEL, DifficultyLevel.BEGINNER, "A journey to explore somewhere new.", "Exploring new places sparks creativity and curiosity."),
        w("CAMP", WordCategory.TRAVEL, DifficultyLevel.BEGINNER, "Sleeping outdoors beneath the stars.", "Camping resets your natural circadian sleep clock in just a weekend."),
        w("ISLAND", WordCategory.TRAVEL, DifficultyLevel.NORMAL, "Land surrounded completely by water.", "Greenland is the world's largest non-continental island."),
        w("VOYAGE", WordCategory.TRAVEL, DifficultyLevel.NORMAL, "A long adventurous journey by sea or space.", "Polynesian navigators crossed thousands of miles of Pacific using wave swells."),
        w("SAFARI", WordCategory.TRAVEL, DifficultyLevel.NORMAL, "A wildlife observation expedition.", "Safari comes from the Swahili word meaning 'journey'."),
        w("HARBOR", WordCategory.TRAVEL, DifficultyLevel.NORMAL, "A sheltered coastal port for ships.", "Natural harbors shaped the growth of the world's great trading cities."),
        w("COMPASS", WordCategory.TRAVEL, DifficultyLevel.HARD, "A magnetic needle pointing north.", "The magnetic compass was invented in China during the Han Dynasty."),
        w("PASSPORT", WordCategory.TRAVEL, DifficultyLevel.EXPERT, "An official travel identity document.", "Most modern passports use only four cover colors: red, blue, green, or black."),
        w("EXPEDITION", WordCategory.TRAVEL, DifficultyLevel.LEGENDARY, "An organized journey of exploration.", "Roald Amundsen led the first expedition to reach the South Pole in 1911."),

        // 17. VEHICLES
        w("CAR", WordCategory.VEHICLES, DifficultyLevel.BEGINNER, "A four-wheeled road vehicle.", "The first practical gasoline automobile was patented in 1886."),
        w("BUS", WordCategory.VEHICLES, DifficultyLevel.BEGINNER, "A large passenger road transport.", "The word bus is short for Latin 'omnibus', meaning 'for all'."),
        w("SHIP", WordCategory.VEHICLES, DifficultyLevel.BEGINNER, "A large ocean-going vessel.", "Modern container ships can carry over 24,000 steel cargo boxes."),
        w("BOAT", WordCategory.VEHICLES, DifficultyLevel.BEGINNER, "A watercraft for rivers and lakes.", "Dugout canoes date back more than 8,000 years."),
        w("TRAIN", WordCategory.VEHICLES, DifficultyLevel.EASY, "Connected railcars gliding on tracks.", "Maglev trains levitate on magnets at speeds over 600 km/h."),
        w("PLANE", WordCategory.VEHICLES, DifficultyLevel.EASY, "A winged flying aircraft.", "The Wright brothers' first powered flight lasted just 12 seconds."),
        w("YACHT", WordCategory.VEHICLES, DifficultyLevel.EASY, "A sleek recreational sailing vessel.", "Yacht derives from the Dutch word 'jacht', meaning 'hunt'."),
        w("ROCKET", WordCategory.VEHICLES, DifficultyLevel.NORMAL, "A spacecraft propelled by exhaust thrust.", "Rockets must hit 11.2 km/s to escape Earth's gravitational pull."),
        w("SUBWAY", WordCategory.VEHICLES, DifficultyLevel.NORMAL, "An underground urban rail system.", "New York's subway has 472 stations, the most of any metro system."),
        w("GLIDER", WordCategory.VEHICLES, DifficultyLevel.NORMAL, "An engineless aircraft riding air currents.", "Sailplane gliders can soar hundreds of kilometers using warm thermal updrafts."),
        w("SUBMARINE", WordCategory.VEHICLES, DifficultyLevel.EXPERT, "A vessel capable of diving deep underwater.", "Deep-sea submersibles withstand pressures over 1,000 times surface air."),
        w("HELICOPTER", WordCategory.VEHICLES, DifficultyLevel.LEGENDARY, "A rotorcraft capable of hovering vertically.", "Leonardo da Vinci sketched an aerial screw ancestor of the helicopter in 1480."),

        // 18. FAMOUS INVENTIONS
        w("GEAR", WordCategory.FAMOUS_INVENTIONS, DifficultyLevel.BEGINNER, "A toothed wheel transmitting motion.", "The ancient Greek Antikythera mechanism used bronze gears to predict eclipses."),
        w("LAMP", WordCategory.FAMOUS_INVENTIONS, DifficultyLevel.BEGINNER, "A device producing light.", "Modern LED lamps use up to 85% less energy than old incandescent bulbs."),
        w("WHEEL", WordCategory.FAMOUS_INVENTIONS, DifficultyLevel.EASY, "A circular rotating disc.", "The wheel was first invented for pottery around 3500 BCE before carts!"),
        w("CLOCK", WordCategory.FAMOUS_INVENTIONS, DifficultyLevel.EASY, "An instrument measuring time.", "Atomic clocks are so precise they lose under one second in 30 billion years."),
        w("RADIO", WordCategory.FAMOUS_INVENTIONS, DifficultyLevel.EASY, "Wireless communication using radio waves.", "Radio waves travel at the speed of light—300,000 km per second."),
        w("CAMERA", WordCategory.FAMOUS_INVENTIONS, DifficultyLevel.NORMAL, "A device capturing photographs.", "The first permanent photograph in 1826 needed an 8-hour exposure."),
        w("ENGINE", WordCategory.FAMOUS_INVENTIONS, DifficultyLevel.NORMAL, "A machine converting energy into motion.", "Steam engines sparked the Industrial Revolution in the 18th century."),
        w("RADAR", WordCategory.FAMOUS_INVENTIONS, DifficultyLevel.EASY, "Detecting distant objects with radio echoes.", "Bats evolved biological sonar millions of years before human radar."),
        w("BATTERY", WordCategory.FAMOUS_INVENTIONS, DifficultyLevel.HARD, "A cell storing chemical energy as electricity.", "Alessandro Volta built the first true electric battery in 1800."),
        w("TELESCOPE", WordCategory.FAMOUS_INVENTIONS, DifficultyLevel.EXPERT, "Optical instrument bringing distant stars close.", "The James Webb Space Telescope observes light from over 13 billion years ago."),
        w("MICROSCOPE", WordCategory.FAMOUS_INVENTIONS, DifficultyLevel.LEGENDARY, "Instrument magnifying tiny invisible worlds.", "Antonie van Leeuwenhoek first discovered bacteria through a hand-ground lens."),

        // 19. GENERAL KNOWLEDGE / FANTASY & OCEAN MYSTERY MIX
        w("GEM", WordCategory.GENERAL_KNOWLEDGE, DifficultyLevel.BEGINNER, "A precious cut crystal stone.", "Emeralds, sapphires, and rubies get their rich hues from trace minerals."),
        w("GOLD", WordCategory.GENERAL_KNOWLEDGE, DifficultyLevel.BEGINNER, "A lustrous rare yellow metal.", "All the gold ever mined on Earth would fit inside three Olympic pools."),
        w("WAVE", WordCategory.GENERAL_KNOWLEDGE, DifficultyLevel.BEGINNER, "Rolling ridge of ocean water.", "Tsunami waves cross the deep ocean as fast as a jetliner."),
        w("PEARL", WordCategory.GENERAL_KNOWLEDGE, DifficultyLevel.EASY, "A lustrous sphere formed inside an oyster.", "Natural pearls take years to form layer by microscopic layer."),
        w("MAGIC", WordCategory.GENERAL_KNOWLEDGE, DifficultyLevel.EASY, "Wonder, enchantment, and illusion.", "Arthur C. Clarke noted that advanced technology looks just like magic."),
        w("QUEST", WordCategory.GENERAL_KNOWLEDGE, DifficultyLevel.EASY, "A heroic search for treasure or wisdom.", "Every great adventure begins with curiosity and a single step."),
        w("DRAGON", WordCategory.GENERAL_KNOWLEDGE, DifficultyLevel.NORMAL, "A legendary winged mythical creature.", "Dragons appear in folklore on almost every continent."),
        w("CASTLE", WordCategory.GENERAL_KNOWLEDGE, DifficultyLevel.NORMAL, "A fortified royal stronghold.", "Spiral castle staircases curved clockwise to favor defenders."),
        w("WIZARD", WordCategory.GENERAL_KNOWLEDGE, DifficultyLevel.NORMAL, "A sage of arcane lore.", "Wizard comes from Middle English 'wys', meaning wise."),
        w("TREASURE", WordCategory.GENERAL_KNOWLEDGE, DifficultyLevel.EXPERT, "A hidden hoard of precious wonders.", "Over 3 million shipwrecks rest across Earth's ocean floors."),
        w("MYSTERY", WordCategory.GENERAL_KNOWLEDGE, DifficultyLevel.HARD, "A captivating puzzle waiting to be solved.", "Solving word puzzles builds cognitive reserve and sharpens focus."),
        w("PHOENIX", WordCategory.GENERAL_KNOWLEDGE, DifficultyLevel.HARD, "A mythic firebird reborn from ashes.", "The phoenix symbolizes renewal and resilience across ancient myths."),
        w("CRYSTAL", WordCategory.GENERAL_KNOWLEDGE, DifficultyLevel.HARD, "A sparkling faceted mineral.", "Giant selenite crystals in Mexico's Naica Cave reach 12 meters long."),
        w("UNICORN", WordCategory.GENERAL_KNOWLEDGE, DifficultyLevel.HARD, "A mythical horned steed.", "The unicorn is the official national animal of Scotland."),
        w("MERMAID", WordCategory.GENERAL_KNOWLEDGE, DifficultyLevel.HARD, "A legendary sea-dwelling voyager.", "Sailors may have mistaken gentle manatees for mermaids at sea."),
        w("TRIDENT", WordCategory.GENERAL_KNOWLEDGE, DifficultyLevel.HARD, "A three-pronged oceanic spear.", "Poseidon's trident symbolized mastery over waves and storms."),
        w("KRAKEN", WordCategory.GENERAL_KNOWLEDGE, DifficultyLevel.NORMAL, "A mythic giant sea monster.", "Giant squid reaching 13 meters likely inspired Kraken legends."),
        w("LEGEND", WordCategory.GENERAL_KNOWLEDGE, DifficultyLevel.NORMAL, "A timeless tale handed down through ages.", "Legends often preserve kernels of real historical events."),

        // 20. ENGLISH VOCABULARY
        w("JOY", WordCategory.ENGLISH_VOCABULARY, DifficultyLevel.BEGINNER, "A feeling of great happiness.", "Smiling releases endorphins that boost mood immediately."),
        w("GLOW", WordCategory.ENGLISH_VOCABULARY, DifficultyLevel.BEGINNER, "To emit a steady warm light.", "Bioluminescent plankton make tropical waves glow electric blue."),
        w("SPARK", WordCategory.ENGLISH_VOCABULARY, DifficultyLevel.EASY, "A bright flash of inspiration or fire.", "One spark of curiosity can launch a lifetime discovery."),
        w("BRAVE", WordCategory.ENGLISH_VOCABULARY, DifficultyLevel.EASY, "Showing courage in facing challenges.", "Courage means acting wisely even when something feels tricky."),
        w("SWIFT", WordCategory.ENGLISH_VOCABULARY, DifficultyLevel.EASY, "Moving quickly and effortlessly.", "Common swifts can stay airborne for ten months without landing."),
        w("VIVID", WordCategory.ENGLISH_VOCABULARY, DifficultyLevel.EASY, "Bright, intense, and full of life.", "Vivid comes from the Latin 'vivere', meaning to live."),
        w("ZENITH", WordCategory.ENGLISH_VOCABULARY, DifficultyLevel.NORMAL, "The highest peak or pinnacle of success.", "In astronomy, the zenith is the point directly overhead."),
        w("WONDER", WordCategory.ENGLISH_VOCABULARY, DifficultyLevel.NORMAL, "A feeling of joyful amazement.", "Aristotle said that philosophy begins in wonder."),
        w("RIDDLE", WordCategory.ENGLISH_VOCABULARY, DifficultyLevel.NORMAL, "A clever puzzling question.", "The oldest recorded riddle was etched on a Sumerian clay tablet 4,000 years ago."),
        w("RADIANT", WordCategory.ENGLISH_VOCABULARY, DifficultyLevel.HARD, "Shining brightly with warmth or joy.", "Radiant energy travels across space as electromagnetic waves."),
        w("HARMONY", WordCategory.ENGLISH_VOCABULARY, DifficultyLevel.HARD, "A pleasing blend of elements or notes.", "Musical harmony arises from simple mathematical ratios of sound frequencies."),
        w("TRIUMPH", WordCategory.ENGLISH_VOCABULARY, DifficultyLevel.HARD, "A glorious victory or achievement.", "Celebrating small wins builds lasting motivation."),
        w("LUMINOUS", WordCategory.ENGLISH_VOCABULARY, DifficultyLevel.EXPERT, "Full of or shedding bright light.", "Fireflies achieve nearly 100% energy efficiency when producing light."),
        w("LABYRINTH", WordCategory.ENGLISH_VOCABULARY, DifficultyLevel.LEGENDARY, "An intricate winding maze.", "Unlike a maze with forks, a classical labyrinth has a single winding path to the center."),
        w("SERENDIPITY", WordCategory.ENGLISH_VOCABULARY, DifficultyLevel.LEGENDARY, "Finding something wonderful by happy chance.", "Penicillin and microwave ovens were both serendipitous discoveries."),

        // =========================================================================
        // EXPANDED HIGH-COMPLEXITY VOCABULARY (HARD / EXPERT / LEGENDARY)
        // Ensures Worlds 4..10 have abundant long, intellectually rich words.
        // =========================================================================

        // NATURE (Complex)
        w("ARCHIPELAGO", WordCategory.NATURE, DifficultyLevel.LEGENDARY, "An extensive chain or cluster of islands.", "Indonesia is the world's largest archipelago with over 17,000 islands."),
        w("BIODIVERSITY", WordCategory.NATURE, DifficultyLevel.LEGENDARY, "The rich variety of life in an ecosystem.", "Tropical rainforests harbor over half of all land-dwelling species."),
        w("PERMAFROST", WordCategory.NATURE, DifficultyLevel.EXPERT, "Ground that remains frozen for years.", "Permafrost covers nearly a quarter of the Northern Hemisphere's land."),
        w("STALACTITE", WordCategory.NATURE, DifficultyLevel.EXPERT, "An icicle-shaped mineral hanging from a cave roof.", "Stalactites grow only a fraction of a millimeter each year."),
        w("AVALANCHE", WordCategory.NATURE, DifficultyLevel.EXPERT, "A rapid rush of snow down a mountainside.", "An avalanche can accelerate to over 130 km/h in seconds."),
        w("PENINSULA", WordCategory.NATURE, DifficultyLevel.EXPERT, "Land bordered by water on three sides.", "The Arabian Peninsula is the largest peninsula on Earth."),
        w("EVERGREEN", WordCategory.NATURE, DifficultyLevel.HARD, "A tree that keeps green foliage year-round.", "Some bristlecone pine evergreens have lived for nearly 5,000 years."),
        w("WATERSHED", WordCategory.NATURE, DifficultyLevel.EXPERT, "An area of land draining into one river system.", "Every drop of rain on a watershed eventually joins the same basin."),
        w("PHOTOSYNTHESIS", WordCategory.NATURE, DifficultyLevel.LEGENDARY, "How plants convert sunlight into chemical energy.", "Photosynthesis produces nearly all the breathable oxygen on Earth."),

        // ANIMALS (Complex)
        w("HIPPOPOTAMUS", WordCategory.ANIMALS, DifficultyLevel.LEGENDARY, "A giant semi-aquatic African river mammal.", "Hippos secrete a natural reddish sunscreen to protect their skin."),
        w("ORANGUTAN", WordCategory.ANIMALS, DifficultyLevel.EXPERT, "An intelligent tree-dwelling great ape.", "Orangutans weave a fresh leafy sleeping nest high in the canopy every night."),
        w("ALBATROSS", WordCategory.ANIMALS, DifficultyLevel.EXPERT, "A seabird with the widest wingspan on Earth.", "Wandering albatrosses can glide for hours without flapping once."),
        w("ARMADILLO", WordCategory.ANIMALS, DifficultyLevel.EXPERT, "A burrowing mammal armored in bony plates.", "Armadillo translates from Spanish as 'little armored one'."),
        w("SALAMANDER", WordCategory.ANIMALS, DifficultyLevel.LEGENDARY, "An amphibian famed for limb regeneration.", "Some salamanders can regenerate entire limbs, tails, and even eye tissue."),
        w("PORCUPINE", WordCategory.ANIMALS, DifficultyLevel.EXPERT, "A herbivorous rodent protected by sharp quills.", "A single North American porcupine wears over 30,000 hollow quills."),
        w("WOLVERINE", WordCategory.ANIMALS, DifficultyLevel.EXPERT, "A fierce solitary northern member of the weasel family.", "Wolverines have frost-resistant fur and giant snowshoe-like paws."),
        w("DRAGONFLY", WordCategory.ANIMALS, DifficultyLevel.HARD, "An agile iridescent winged insect.", "Dragonflies can fly forwards, backwards, and even upside down."),
        w("BARRACUDA", WordCategory.ANIMALS, DifficultyLevel.EXPERT, "A sleek ray-finned predatory reef fish.", "Great barracudas can burst to speeds near 58 km/h to catch prey."),
        w("SCORPION", WordCategory.ANIMALS, DifficultyLevel.HARD, "An eight-legged arachnid with a curved stinger.", "Scorpions fluoresce bright neon cyan under ultraviolet light."),

        // FRUITS (Complex)
        w("WATERMELON", WordCategory.FRUITS, DifficultyLevel.EXPERT, "A juicy striped summer melon.", "Watermelon is about 92% water and was cultivated in ancient Africa."),
        w("PASSIONFRUIT", WordCategory.FRUITS, DifficultyLevel.LEGENDARY, "An aromatic tropical fruit with tangy seeds.", "Its ornate blossoms inspired explorers with their intricate star-like petals."),
        w("BLACKBERRY", WordCategory.FRUITS, DifficultyLevel.EXPERT, "A dark cluster of sweet drupelets.", "Each glossy bump on a blackberry is actually its own tiny fruit."),
        w("GRAPEFRUIT", WordCategory.FRUITS, DifficultyLevel.EXPERT, "A large tart ruby or yellow citrus.", "Grapefruit arose in 18th-century Barbados as a natural hybrid of pomelo and sweet orange."),
        w("CANTALOUPE", WordCategory.FRUITS, DifficultyLevel.LEGENDARY, "A fragrant orange-fleshed netted melon.", "Cantaloupe is named after Cantalupo, a papal estate near Rome."),
        w("CLEMENTINE", WordCategory.FRUITS, DifficultyLevel.LEGENDARY, "A sweet seedless easy-peel mandarin.", "Clementines are a natural hybrid between willowleaf mandarin and sweet orange."),
        w("TANGERINE", WordCategory.FRUITS, DifficultyLevel.EXPERT, "A bright reddish-orange citrus fruit.", "Tangerines take their name from the port city of Tangier, Morocco."),
        w("PERSIMMON", WordCategory.FRUITS, DifficultyLevel.EXPERT, "A honey-sweet autumn orange fruit.", "Its botanical name Diospyros means 'fruit of the gods'."),
        w("NECTARINE", WordCategory.FRUITS, DifficultyLevel.EXPERT, "A smooth-skinned genetic cousin of the peach.", "Only a single recessive gene separates fuzzy peaches from smooth nectarines."),

        // VEGETABLES (Complex)
        w("CAULIFLOWER", WordCategory.VEGETABLES, DifficultyLevel.LEGENDARY, "A white compact head of edible flower buds.", "Cauliflower also grows naturally in vibrant purple, orange, and green."),
        w("ASPARAGUS", WordCategory.VEGETABLES, DifficultyLevel.EXPERT, "Tender green spring spears.", "On warm spring days, asparagus shoots can grow up to 15 cm in 24 hours."),
        w("AUBERGINE", WordCategory.VEGETABLES, DifficultyLevel.EXPERT, "A glossy purple nightshade fruit cooked as a vegetable.", "Aubergine is also widely known as eggplant or brinjal."),
        w("WATERCRESS", WordCategory.VEGETABLES, DifficultyLevel.LEGENDARY, "A peppery aquatic leafy green.", "Watercress has been cultivated alongside clear springs for over 2,000 years."),
        w("HORSERADISH", WordCategory.VEGETABLES, DifficultyLevel.LEGENDARY, "A pungent white root with a sharp zing.", "Its fiery aroma activates only when the root cells are grated or crushed."),
        w("ZUCCHINI", WordCategory.VEGETABLES, DifficultyLevel.HARD, "A tender dark-green summer squash.", "Zucchini blossoms are a prized culinary delicacy in Italy and Mexico."),
        w("COURGETTE", WordCategory.VEGETABLES, DifficultyLevel.EXPERT, "The British and French name for tender zucchini.", "Botanically a fruit, courgettes are harvested young for delicate flavor."),
        w("RADICCHIO", WordCategory.VEGETABLES, DifficultyLevel.EXPERT, "A crisp burgundy-and-white leaf chicory.", "Grilling radicchio mellows its bitterness into a rich savory sweetness."),

        // COUNTRIES (Complex)
        w("ARGENTINA", WordCategory.COUNTRIES, DifficultyLevel.EXPERT, "South American land of tango and Patagonia.", "Argentina's name comes from the Latin 'argentum', meaning silver."),
        w("MADAGASCAR", WordCategory.COUNTRIES, DifficultyLevel.LEGENDARY, "Giant Indian Ocean island of unique wildlife.", "Over 90% of Madagascar's wildlife is found nowhere else on Earth."),
        w("INDONESIA", WordCategory.COUNTRIES, DifficultyLevel.EXPERT, "Equatorial archipelago of volcanoes and coral seas.", "Indonesia is home to the Komodo dragon, the world's largest living lizard."),
        w("PHILIPPINES", WordCategory.COUNTRIES, DifficultyLevel.LEGENDARY, "Southeast Asian archipelago of 7,600+ islands.", "The Philippines is a global hotspot of marine biodiversity."),
        w("KAZAKHSTAN", WordCategory.COUNTRIES, DifficultyLevel.LEGENDARY, "Vast Central Asian steppe nation.", "Wild apple forests in Kazakhstan are the ancestral home of modern apples."),
        w("NETHERLANDS", WordCategory.COUNTRIES, DifficultyLevel.LEGENDARY, "Lowland European nation of canals and tulips.", "Roughly a third of the Netherlands lies below sea level."),
        w("VENEZUELA", WordCategory.COUNTRIES, DifficultyLevel.EXPERT, "Northern South American nation of tepuis and falls.", "Venezuela hosts Angel Falls, the highest uninterrupted waterfall on Earth."),
        w("COLOMBIA", WordCategory.COUNTRIES, DifficultyLevel.HARD, "Andean nation linking Caribbean and Pacific coasts.", "Colombia has more species of birds than any other country on Earth."),

        // CITIES (Complex)
        w("BARCELONA", WordCategory.CITIES, DifficultyLevel.EXPERT, "Catalan coastal capital of modernist architecture.", "Antoni Gaudi's Sagrada Familia has been under construction since 1882."),
        w("REYKJAVIK", WordCategory.CITIES, DifficultyLevel.LEGENDARY, "The world's northernmost capital of a sovereign state.", "Geothermal springs heat almost every home and sidewalk in Reykjavik."),
        w("ALEXANDRIA", WordCategory.CITIES, DifficultyLevel.LEGENDARY, "Historic Mediterranean port city of Egypt.", "Its ancient Lighthouse of Pharos was one of the Seven Wonders of the World."),
        w("AMSTERDAM", WordCategory.CITIES, DifficultyLevel.EXPERT, "Dutch capital woven with concentric canals.", "Amsterdam has more bicycles than permanent residents."),
        w("MELBOURNE", WordCategory.CITIES, DifficultyLevel.EXPERT, "Australia's cultural and coffee capital.", "Melbourne operates the largest urban tram network in the world."),
        w("STOCKHOLM", WordCategory.CITIES, DifficultyLevel.EXPERT, "Swedish capital spread across 14 islands.", "More than 50 bridges connect Stockholm's scenic archipelago neighborhoods."),
        w("EDINBURGH", WordCategory.CITIES, DifficultyLevel.EXPERT, "Scotland's cliffside capital of castles and festivals.", "Edinburgh Castle sits atop an extinct volcano called Castle Rock."),
        w("MARRAKECH", WordCategory.CITIES, DifficultyLevel.LEGENDARY, "Morocco's ochre-walled city of souks and gardens.", "Known as the Red City for its sun-baked clay ramparts."),
        w("JERUSALEM", WordCategory.CITIES, DifficultyLevel.EXPERT, "Ancient hilltop city treasured across millennia.", "Jerusalem's Old City walls surround quarters dating back thousands of years."),

        // SPORTS (Complex)
        w("GYMNASTICS", WordCategory.SPORTS, DifficultyLevel.LEGENDARY, "Athletic mastery of balance, flips, and strength.", "Gymnastics has been contested at every modern Summer Olympics since 1896."),
        w("BASKETBALL", WordCategory.SPORTS, DifficultyLevel.LEGENDARY, "Fast-paced five-on-five court game.", "The first basketball games in 1891 used actual peach baskets as hoops."),
        w("VOLLEYBALL", WordCategory.SPORTS, DifficultyLevel.EXPERT, "High-flying team net sport.", "Volleyball was invented in 1895 under the original name 'Mintonette'."),
        w("TRIATHLON", WordCategory.SPORTS, DifficultyLevel.EXPERT, "Endurance race combining swim, bike, and run.", "The first modern triathlon took place in San Diego in 1974."),
        w("DECATHLON", WordCategory.SPORTS, DifficultyLevel.LEGENDARY, "Ten-event track and field test of all-around skill.", "Decathlon winners are traditionally celebrated as the world's greatest all-around athletes."),
        w("EQUESTRIAN", WordCategory.SPORTS, DifficultyLevel.LEGENDARY, "The skilled sport of horseback riding and jumping.", "Equestrian is one of the few Olympic sports where athletes partner with an animal."),
        w("TAEKWONDO", WordCategory.SPORTS, DifficultyLevel.EXPERT, "Korean martial art renowned for spinning kicks.", "Taekwondo translates to 'the way of the foot and fist'."),
        w("SNOWBOARD", WordCategory.SPORTS, DifficultyLevel.EXPERT, "Carving down snowy slopes on a single board.", "Snowboarding evolved from surfing and skateboarding in the 1960s."),
        w("WRESTLING", WordCategory.SPORTS, DifficultyLevel.HARD, "Ancient grappling sport of leverage and balance.", "Cave paintings in France depict wrestling scenes over 15,000 years old."),

        // TECHNOLOGY (Complex)
        w("CYBERNETICS", WordCategory.TECHNOLOGY, DifficultyLevel.LEGENDARY, "The study of control and feedback in machines and life.", "Coined from the Greek word for 'steersman'."),
        w("BLOCKCHAIN", WordCategory.TECHNOLOGY, DifficultyLevel.LEGENDARY, "A distributed ledger of cryptographically linked blocks.", "Each block contains a cryptographic hash of the previous block."),
        w("TRANSISTOR", WordCategory.TECHNOLOGY, DifficultyLevel.LEGENDARY, "A tiny semiconductor switch powering all modern electronics.", "The transistor is widely hailed as the most manufactured invention in history."),
        w("HOLOGRAPHIC", WordCategory.TECHNOLOGY, DifficultyLevel.LEGENDARY, "Creating three-dimensional images using light interference.", "Holography earned physicist Dennis Gabor the 1971 Nobel Prize."),
        w("MICROCHIP", WordCategory.TECHNOLOGY, DifficultyLevel.EXPERT, "An integrated circuit etched onto a tiny silicon wafer.", "Modern lithography uses extreme ultraviolet light to etch nanometer transistors."),
        w("SATELLITE", WordCategory.TECHNOLOGY, DifficultyLevel.EXPERT, "An orbiting craft relaying data, navigation, or imagery.", "GPS satellites adjust their atomic clocks for Einstein's relativity every day."),
        w("MAINFRAME", WordCategory.TECHNOLOGY, DifficultyLevel.EXPERT, "A high-reliability computer handling massive workloads.", "Mainframes still process billions of bank and airline transactions daily."),
        w("AUTOMATION", WordCategory.TECHNOLOGY, DifficultyLevel.LEGENDARY, "Using smart systems to perform tasks automatically.", "Precision robotic arms assemble intricate electronics at micron accuracy."),
        w("BANDWIDTH", WordCategory.TECHNOLOGY, DifficultyLevel.EXPERT, "The maximum rate of data transfer across a link.", "Fiber-optic cables transmit pulses of light at terabits per second."),
        w("INTERFACE", WordCategory.TECHNOLOGY, DifficultyLevel.EXPERT, "The shared boundary where users or systems interact.", "Great interface design turns complex technology into effortless intuition."),

        // SCIENCE (Complex)
        w("THERMODYNAMICS", WordCategory.SCIENCE, DifficultyLevel.LEGENDARY, "Physics of heat, energy, and entropy.", "Thermodynamics explains everything from engines to the lifecycle of stars."),
        w("ELECTROMAGNET", WordCategory.SCIENCE, DifficultyLevel.LEGENDARY, "A magnet powered by electric current through a coil.", "Electromagnets lift scrap metal and propel high-speed maglev trains."),
        w("CHLOROPHYLL", WordCategory.SCIENCE, DifficultyLevel.LEGENDARY, "Green plant pigment that captures sunlight.", "Chlorophyll reflects green wavelengths while absorbing red and blue light."),
        w("CHROMOSOME", WordCategory.SCIENCE, DifficultyLevel.LEGENDARY, "A tightly coiled strand of DNA carrying genes.", "Human cells normally contain 23 pairs of chromosomes."),
        w("HYPOTHESIS", WordCategory.SCIENCE, DifficultyLevel.EXPERT, "A testable scientific explanation or prediction.", "Every breakthrough experiment begins with a sharp hypothesis."),
        w("REFRACTION", WordCategory.SCIENCE, DifficultyLevel.EXPERT, "The bending of light as it passes between materials.", "Refraction is why a straw looks bent inside a glass of water."),
        w("EXPERIMENT", WordCategory.SCIENCE, DifficultyLevel.EXPERT, "A controlled test designed to verify a discovery.", "Repeatable experiments turn curious guesses into solid science."),
        w("EVOLUTION", WordCategory.SCIENCE, DifficultyLevel.EXPERT, "Gradual adaptation of species over generations.", "Galapagos finches inspired Darwin's theory of natural selection."),
        w("PHOTONICS", WordCategory.SCIENCE, DifficultyLevel.EXPERT, "The science of generating and harnessing photons of light.", "Photonics drives lasers, solar cells, and fiber-optic networks."),

        // FOOD (Complex)
        w("RATATOUILLE", WordCategory.FOOD, DifficultyLevel.LEGENDARY, "A Provençal stew of layered summer vegetables.", "Its name comes from the French word 'touiller', meaning to stir up."),
        w("CAPPUCCINO", WordCategory.FOOD, DifficultyLevel.LEGENDARY, "Espresso crowned with velvety steamed milk foam.", "Named after the warm brown robes of Capuchin monks."),
        w("BRUSCHETTA", WordCategory.FOOD, DifficultyLevel.LEGENDARY, "Char-grilled Italian bread rubbed with garlic and olive oil.", "Properly pronounced 'broo-SKET-tah' in Italian."),
        w("QUESADILLA", WordCategory.FOOD, DifficultyLevel.LEGENDARY, "A warm toasted tortilla filled with melted cheese.", "Its name literally means 'little cheesy thing' in Spanish."),
        w("MINESTRONE", WordCategory.FOOD, DifficultyLevel.LEGENDARY, "A hearty Italian vegetable and pasta soup.", "Minestrone has no single fixed recipe—it changes with every harvest season."),
        w("GUACAMOLE", WordCategory.FOOD, DifficultyLevel.EXPERT, "Creamy mashed avocado dip with lime and herbs.", "The Aztecs called this emerald spread 'ahuacamolli' over 500 years ago."),
        w("SOURDOUGH", WordCategory.FOOD, DifficultyLevel.EXPERT, "Artisan bread leavened by wild natural fermentation.", "Some bakery sourdough starters have been kept alive for over a century."),
        w("TIRAMISU", WordCategory.FOOD, DifficultyLevel.EXPERT, "Coffee-soaked ladyfingers layered with mascarpone.", "Tiramisu translates poetically to 'pick me up' in Italian."),
        w("CINNAMON", WordCategory.FOOD, DifficultyLevel.HARD, "A fragrant sweet spice rolled from inner tree bark.", "Ancient merchants once prized cinnamon more highly than gold."),

        // PROFESSIONS (Complex)
        w("ARCHAEOLOGIST", WordCategory.PROFESSIONS, DifficultyLevel.LEGENDARY, "A scientist uncovering past human cultures from artifacts.", "Modern archaeologists use satellite radar to spot buried cities beneath jungles."),
        w("CARTOGRAPHER", WordCategory.PROFESSIONS, DifficultyLevel.LEGENDARY, "An expert craftsman and scientist of mapmaking.", "Early cartographers drew sea monsters on uncharted ocean corners."),
        w("ASTROPHYSICIST", WordCategory.PROFESSIONS, DifficultyLevel.LEGENDARY, "A physicist decoding the birth and laws of stars and galaxies.", "Astrophysicists measure starlight colors to learn what distant planets are made of."),
        w("PHARMACIST", WordCategory.PROFESSIONS, DifficultyLevel.EXPERT, "A healthcare specialist in safe medicines and chemistry.", "The mortar and pestle has symbolized apothecaries for over 2,000 years."),
        w("JOURNALIST", WordCategory.PROFESSIONS, DifficultyLevel.EXPERT, "A reporter investigating and sharing accurate stories.", "Investigative journalists verify facts across multiple independent sources."),
        w("CONDUCTOR", WordCategory.PROFESSIONS, DifficultyLevel.EXPERT, "A musician guiding an orchestra with expressive gestures.", "Conductors began using slender batons in the early 1800s."),
        w("BOTANIST", WordCategory.PROFESSIONS, DifficultyLevel.HARD, "A biologist dedicated to the study of plants.", "Botanists have cataloged nearly 400,000 species of plants on Earth."),
        w("DIPLOMAT", WordCategory.PROFESSIONS, DifficultyLevel.HARD, "An envoy building peace and cooperation between nations.", "Diplomacy blends cultural fluency, negotiation, and patience."),
        w("SURGEON", WordCategory.PROFESSIONS, DifficultyLevel.HARD, "A physician performing intricate medical operations.", "Modern robotic-assisted surgery enables microscopic precision."),

        // EDUCATION (Complex)
        w("ENCYCLOPEDIA", WordCategory.EDUCATION, DifficultyLevel.LEGENDARY, "A comprehensive reference spanning all branches of knowledge.", "Comes from Greek meaning 'well-rounded education'."),
        w("MATHEMATICS", WordCategory.EDUCATION, DifficultyLevel.LEGENDARY, "The abstract language of patterns, shapes, and logic.", "Galileo called mathematics the alphabet in which the universe is written."),
        w("CURRICULUM", WordCategory.EDUCATION, DifficultyLevel.LEGENDARY, "A structured journey of courses and skills.", "Curriculum comes from Latin meaning 'a running course'."),
        w("UNIVERSITY", WordCategory.EDUCATION, DifficultyLevel.EXPERT, "An institution of higher learning and research.", "The University of Bologna, founded in 1088, is Europe's oldest continuously operating university."),
        w("PHILOSOPHY", WordCategory.EDUCATION, DifficultyLevel.EXPERT, "The deep inquiry into knowledge, ethics, and meaning.", "Philosophy literally translates from Greek as 'love of wisdom'."),
        w("LITERATURE", WordCategory.EDUCATION, DifficultyLevel.EXPERT, "Written art of stories, poems, and enduring ideas.", "Reading literary fiction strengthens empathy and imagination."),
        w("SYMPOSIUM", WordCategory.EDUCATION, DifficultyLevel.EXPERT, "A lively gathering of thinkers sharing discoveries.", "Ancient Greek symposiums blended philosophy, music, and debate."),
        w("ASTRONOMY", WordCategory.EDUCATION, DifficultyLevel.EXPERT, "The scientific study of celestial bodies and space.", "Astronomy is one of humanity's oldest natural sciences."),
        w("GEOGRAPHY", WordCategory.EDUCATION, DifficultyLevel.EXPERT, "The study of Earth's landscapes, climates, and people.", "Eratosthenes calculated Earth's circumference using shadows over 2,200 years ago."),

        // SPACE (Complex)
        w("CONSTELLATION", WordCategory.SPACE, DifficultyLevel.LEGENDARY, "A recognizable pattern of stars across the night sky.", "Astronomers officially recognize 88 constellations covering the celestial sphere."),
        w("INTERSTELLAR", WordCategory.SPACE, DifficultyLevel.LEGENDARY, "Traveling or existing between distant stars.", "Voyager 1 entered interstellar space in 2012, over 18 billion km from the Sun."),
        w("OBSERVATORY", WordCategory.SPACE, DifficultyLevel.LEGENDARY, "A domed sanctuary housing powerful telescopes.", "High-altitude observatories sit above dry mountain air for crystal-clear stargazing."),
        w("GRAVITATION", WordCategory.SPACE, DifficultyLevel.LEGENDARY, "The universal pull binding moons, planets, and galaxies.", "Gravity bends not only matter, but also beams of starlight."),
        w("SPACECRAFT", WordCategory.SPACE, DifficultyLevel.EXPERT, "A vehicle engineered to travel beyond Earth's atmosphere.", "Deep-space probes use planetary gravity slingshots to boost speed without fuel."),
        w("EXOPLANET", WordCategory.SPACE, DifficultyLevel.EXPERT, "A planet orbiting a star beyond our Solar System.", "Some exoplanets rain molten glass or orbit twin suns."),
        w("METEORITE", WordCategory.SPACE, DifficultyLevel.EXPERT, "A space rock that survives entry to land on Earth.", "Some ancient meteorites are older than Earth itself—over 4.5 billion years old."),
        w("COSMOLOGY", WordCategory.SPACE, DifficultyLevel.EXPERT, "The science of the origin and evolution of the universe.", "Cosmic microwave background light is an echo from the universe's infancy."),
        w("QUASAR", WordCategory.SPACE, DifficultyLevel.HARD, "An ultra-bright active galactic core powered by a black hole.", "A single quasar can outshine an entire galaxy of hundreds of billions of stars."),

        // HISTORY (Complex)
        w("CIVILIZATION", WordCategory.HISTORY, DifficultyLevel.LEGENDARY, "A complex society with cities, writing, and art.", "Early river civilizations blossomed along the Nile, Tigris, Indus, and Yellow rivers."),
        w("RENAISSANCE", WordCategory.HISTORY, DifficultyLevel.LEGENDARY, "Europe's vibrant rebirth of art, science, and architecture.", "Renaissance literally means 'rebirth' in French."),
        w("MESOPOTAMIA", WordCategory.HISTORY, DifficultyLevel.LEGENDARY, "Ancient cradle of writing between the Tigris and Euphrates.", "Sumerians in Mesopotamia invented cuneiform writing around 3200 BCE."),
        w("SARCOPHAGUS", WordCategory.HISTORY, DifficultyLevel.LEGENDARY, "An intricately carved ancient stone coffin.", "Pharaohs' sarcophagi were inscribed with protective spells for the afterlife."),
        w("HIEROGLYPH", WordCategory.HISTORY, DifficultyLevel.LEGENDARY, "A sacred pictorial symbol of ancient Egyptian writing.", "The Rosetta Stone unlocked hieroglyphs for modern scholars in 1822."),
        w("ARCHAEOLOGY", WordCategory.HISTORY, DifficultyLevel.LEGENDARY, "The study of human history through excavated remains.", "Even microscopic pollen grains help archaeologists reconstruct ancient diets."),
        w("CLEOPATRA", WordCategory.HISTORY, DifficultyLevel.EXPERT, "The brilliant polyglot final pharaoh of Ptolemaic Egypt.", "Cleopatra spoke at least nine languages and studied astronomy and medicine."),
        w("CHRONICLE", WordCategory.HISTORY, DifficultyLevel.EXPERT, "A detailed historical account ordered by time.", "Royal chronicles preserved dates of eclipses, treaties, and harvests."),
        w("CENTURION", WordCategory.HISTORY, DifficultyLevel.EXPERT, "A seasoned officer commanding a Roman legion unit.", "Roman centurions wore distinctive transverse crests on their helmets."),

        // HUMAN BODY (Complex)
        w("CIRCULATORY", WordCategory.HUMAN_BODY, DifficultyLevel.LEGENDARY, "The body's highway of heart, veins, and arteries.", "Laid end to end, your blood vessels would circle Earth more than twice."),
        w("RESPIRATORY", WordCategory.HUMAN_BODY, DifficultyLevel.LEGENDARY, "The system of airways and lungs powering every breath.", "You take roughly 20,000 breaths every single day."),
        w("HEMOGLOBIN", WordCategory.HUMAN_BODY, DifficultyLevel.LEGENDARY, "Iron-rich protein in red blood cells carrying oxygen.", "Iron inside hemoglobin gives human blood its bright crimson color."),
        w("CEREBELLUM", WordCategory.HUMAN_BODY, DifficultyLevel.LEGENDARY, "The brain region coordinating balance and precision motion.", "Although only 10% of brain volume, the cerebellum holds over half its neurons."),
        w("METABOLISM", WordCategory.HUMAN_BODY, DifficultyLevel.LEGENDARY, "Chemical reactions converting food into cellular energy.", "Your body continuously fuels trillions of cells even while you sleep."),
        w("ADRENALINE", WordCategory.HUMAN_BODY, DifficultyLevel.LEGENDARY, "A fast-acting hormone sharpening reflexes and focus.", "Adrenaline boosts heart rate and alertness within seconds."),
        w("COLLARBONE", WordCategory.HUMAN_BODY, DifficultyLevel.EXPERT, "The slender strut linking shoulder to sternum.", "The clavicle is the first bone to begin ossifying before birth."),
        w("CARTILAGE", WordCategory.HUMAN_BODY, DifficultyLevel.EXPERT, "Smooth flexible tissue cushioning joints and ears.", "Shark skeletons are made entirely of lightweight cartilage."),
        w("DIAPHRAGM", WordCategory.HUMAN_BODY, DifficultyLevel.EXPERT, "The dome-shaped muscle driving every inhale.", "Hiccups happen when the diaphragm contracts suddenly."),

        // TRAVEL (Complex)
        w("DESTINATION", WordCategory.TRAVEL, DifficultyLevel.LEGENDARY, "The inspiring place waiting at the end of a journey.", "Sometimes the unexpected detours become the favorite part of any trip."),
        w("WANDERLUST", WordCategory.TRAVEL, DifficultyLevel.LEGENDARY, "A deep joyful longing to explore the wider world.", "Borrowed from German combining 'wandern' (to hike) and 'Lust' (desire)."),
        w("CARTOGRAPHY", WordCategory.TRAVEL, DifficultyLevel.LEGENDARY, "The art and science of charting worlds and routes.", "Satellite lasers now map ocean floors and rainforest canopies in 3D."),
        w("PILGRIMAGE", WordCategory.TRAVEL, DifficultyLevel.LEGENDARY, "A meaningful journey to a storied destination.", "Historic routes like Japan's Kumano Kodo have welcomed travelers for a millennium."),
        w("ADVENTURER", WordCategory.TRAVEL, DifficultyLevel.EXPERT, "A bold explorer eager for new horizons.", "Curiosity has guided human adventurers to every continent and the Moon."),
        w("BACKPACKER", WordCategory.TRAVEL, DifficultyLevel.EXPERT, "An independent traveler carrying essentials on their back.", "Traveling light unlocks remote mountain trails and spontaneous routes."),
        w("ITINERARY", WordCategory.TRAVEL, DifficultyLevel.EXPERT, "A curated route and schedule of stops.", "From Latin 'iter', meaning a journey or path."),
        w("EXCURSION", WordCategory.TRAVEL, DifficultyLevel.EXPERT, "A lively short trip taken for discovery and fun.", "Day excursions reveal hidden coves, villages, and scenic overlooks."),

        // VEHICLES (Complex)
        w("LOCOMOTIVE", WordCategory.VEHICLES, DifficultyLevel.LEGENDARY, "A powerful rail engine pulling long trains.", "Early steam locomotives transformed continents into connected networks."),
        w("HOVERCRAFT", WordCategory.VEHICLES, DifficultyLevel.LEGENDARY, "An amphibious craft gliding on a cushion of air.", "Hovercraft skim effortlessly over water, ice, sand, and mud."),
        w("AMPHIBIOUS", WordCategory.VEHICLES, DifficultyLevel.LEGENDARY, "Engineered to travel seamlessly on both land and water.", "Amphibious rescue vehicles reach flooded regions ordinary trucks cannot."),
        w("MOTORCYCLE", WordCategory.VEHICLES, DifficultyLevel.EXPERT, "A nimble two-wheeled motorized road machine.", "Gyroscopic and steering forces keep motorcycles balanced in motion."),
        w("CATAMARAN", WordCategory.VEHICLES, DifficultyLevel.EXPERT, "A twin-hulled high-speed sailing vessel.", "Catamaran derives from the Tamil word 'kattumaram', meaning tied logs."),
        w("DIRIGIBLE", WordCategory.VEHICLES, DifficultyLevel.EXPERT, "A steerable lighter-than-air skyship.", "Modern dirigibles use safe, non-flammable helium gas for lift."),
        w("SPACESHIP", WordCategory.VEHICLES, DifficultyLevel.EXPERT, "A crewed vessel built for voyages beyond the sky.", "Reusable orbital rockets now land upright back on ocean drone ships."),
        w("SPEEDBOAT", WordCategory.VEHICLES, DifficultyLevel.HARD, "A sleek planing craft built to skim across waves.", "V-shaped hulls slice smoothly through choppy water at speed."),
        w("MONORAIL", WordCategory.VEHICLES, DifficultyLevel.HARD, "A streamlined train gliding along a single elevated beam.", "Tokyo's Haneda Monorail has safely carried billions of passengers since 1964."),

        // FAMOUS INVENTIONS (Complex)
        w("ELECTRICITY", WordCategory.FAMOUS_INVENTIONS, DifficultyLevel.LEGENDARY, "Harnessed flow of electric charge illuminating modern life.", "Michael Faraday discovered electromagnetic induction in 1831."),
        w("PHOTOGRAPHY", WordCategory.FAMOUS_INVENTIONS, DifficultyLevel.LEGENDARY, "The art and technology of capturing light permanently.", "Photography comes from Greek words meaning 'drawing with light'."),
        w("STETHOSCOPE", WordCategory.FAMOUS_INVENTIONS, DifficultyLevel.LEGENDARY, "An acoustic medical instrument for listening to heartbeats.", "Invented by Rene Laennec in Paris in 1816."),
        w("THERMOMETER", WordCategory.FAMOUS_INVENTIONS, DifficultyLevel.LEGENDARY, "A precision gauge for measuring temperature.", "Daniel Fahrenheit introduced the first accurate mercury thermometer in 1714."),
        w("CHRONOMETER", WordCategory.FAMOUS_INVENTIONS, DifficultyLevel.LEGENDARY, "An ultra-accurate timepiece vital for ocean navigation.", "John Harrison's marine chronometer finally solved longitude at sea."),
        w("SEISMOGRAPH", WordCategory.FAMOUS_INVENTIONS, DifficultyLevel.LEGENDARY, "A sensitive instrument recording Earth's seismic waves.", "Zhang Heng built the earliest earthquake detector in China in 132 CE."),
        w("SUBMERSIBLE", WordCategory.FAMOUS_INVENTIONS, DifficultyLevel.LEGENDARY, "A deep-ocean craft built for abyssal exploration.", "Submersibles have descended nearly 11 km to the Mariana Trench floor."),
        w("BINOCULARS", WordCategory.FAMOUS_INVENTIONS, DifficultyLevel.EXPERT, "Twin optical lenses bringing distant vistas close.", "Prisms inside binoculars fold light paths so they stay compact."),
        w("GYROSCOPE", WordCategory.FAMOUS_INVENTIONS, DifficultyLevel.EXPERT, "A spinning wheel maintaining steady orientation.", "Tiny MEMS gyroscopes detect rotation inside every smartphone and spacecraft."),
        w("TELEGRAPH", WordCategory.FAMOUS_INVENTIONS, DifficultyLevel.EXPERT, "Long-distance messaging via electric pulses.", "The telegraph linked continents in minutes instead of months by ship."),
        w("PENDULUM", WordCategory.FAMOUS_INVENTIONS, DifficultyLevel.HARD, "A swinging weight regulating rhythmic timekeeping.", "Galileo noticed a chandelier's steady swing timed like a heartbeat."),

        // GENERAL KNOWLEDGE / FANTASY & OCEAN MYSTERY (Complex)
        w("ENCHANTMENT", WordCategory.GENERAL_KNOWLEDGE, DifficultyLevel.LEGENDARY, "A wondrous spell or aura of magical delight.", "Storytellers have woven tales of enchantment around campfires for millennia."),
        w("CHRONICLES", WordCategory.GENERAL_KNOWLEDGE, DifficultyLevel.LEGENDARY, "Epic collected tales of mythic realms and heroes.", "Fantasy chronicles often map entire imaginary continents and languages."),
        w("LEVIATHAN", WordCategory.GENERAL_KNOWLEDGE, DifficultyLevel.LEGENDARY, "A colossal legendary creature of the deep sea.", "Ancient mariners charted giant leviathans across unexplored oceans."),
        w("EXCALIBUR", WordCategory.GENERAL_KNOWLEDGE, DifficultyLevel.EXPERT, "The fabled gleaming sword of Arthurian legend.", "Arthurian tales have inspired art, books, and games for nearly 1,000 years."),
        w("ALCHEMIST", WordCategory.GENERAL_KNOWLEDGE, DifficultyLevel.EXPERT, "A medieval seeker of elixirs and transmutation.", "Early alchemists invented distillation flasks and lab tools still used in chemistry."),
        w("SANCTUARY", WordCategory.GENERAL_KNOWLEDGE, DifficultyLevel.EXPERT, "A serene hidden refuge of peace and wonder.", "Marine sanctuaries protect fragile coral gardens for future generations."),
        w("TALISMAN", WordCategory.GENERAL_KNOWLEDGE, DifficultyLevel.EXPERT, "A carved charm believed to bring luck and courage.", "Ancient travelers carried inscribed talismans across deserts and seas."),
        w("GRIMOIRE", WordCategory.GENERAL_KNOWLEDGE, DifficultyLevel.EXPERT, "An ancient illustrated book of arcane spells.", "The word grimoire shares its root with the English word 'grammar'."),
        w("ODYSSEY", WordCategory.GENERAL_KNOWLEDGE, DifficultyLevel.HARD, "A grand eventful voyage filled with trials and wonders.", "Named after Homer's epic tale of Odysseus sailing home to Ithaca."),

        // ENGLISH VOCABULARY (Complex)
        w("QUINTESSENCE", WordCategory.ENGLISH_VOCABULARY, DifficultyLevel.LEGENDARY, "The purest and most perfect example of a quality.", "Literally 'fifth essence' in medieval philosophy, beyond earth, air, fire, and water."),
        w("METAMORPHOSIS", WordCategory.ENGLISH_VOCABULARY, DifficultyLevel.LEGENDARY, "A dramatic magical transformation of form.", "Butterflies undergo complete metamorphosis inside a chrysalis."),
        w("KALEIDOSCOPE", WordCategory.ENGLISH_VOCABULARY, DifficultyLevel.LEGENDARY, "A mirrored tube turning light into shifting symmetry.", "Invented in 1816 by Scottish physicist Sir David Brewster."),
        w("PERSEVERANCE", WordCategory.ENGLISH_VOCABULARY, DifficultyLevel.LEGENDARY, "Steadfast determination even when challenges grow tough.", "NASA named its Mars 2020 rover Perseverance in honor of human grit."),
        w("EXTRAORDINARY", WordCategory.ENGLISH_VOCABULARY, DifficultyLevel.LEGENDARY, "Remarkably beyond the ordinary or expected.", "Small daily curiosity compounds into extraordinary skill."),
        w("EQUILIBRIUM", WordCategory.ENGLISH_VOCABULARY, DifficultyLevel.LEGENDARY, "A harmonious state of steady balance.", "Nature constantly seeks equilibrium across ecosystems and climates."),
        w("MAGNIFICENT", WordCategory.ENGLISH_VOCABULARY, DifficultyLevel.LEGENDARY, "Grand, splendid, and breathtaking in beauty.", "From Latin 'magnificus', meaning doing great deeds."),
        w("INGENUITY", WordCategory.ENGLISH_VOCABULARY, DifficultyLevel.EXPERT, "Clever inventive resourcefulness in solving puzzles.", "NASA's Ingenuity helicopter completed 72 historic flights on Mars."),
        w("EPHEMERAL", WordCategory.ENGLISH_VOCABULARY, DifficultyLevel.EXPERT, "Lasting for only a brief, precious moment.", "Cherry blossoms and rainbows are classic emblems of ephemeral beauty."),
        w("RESILIENT", WordCategory.ENGLISH_VOCABULARY, DifficultyLevel.EXPERT, "Able to spring back stronger after setbacks.", "Bamboo bends gracefully in fierce winds without snapping."),
        w("ELOQUENT", WordCategory.ENGLISH_VOCABULARY, DifficultyLevel.EXPERT, "Fluent, vivid, and deeply persuasive in expression.", "Great speakers weave clarity, rhythm, and warmth together.")
    ).distinctBy { it.text }

    private val byCategory: Map<WordCategory, List<WordEntry>> = allWords.groupBy { it.category }

    fun wordsForCategory(
        category: WordCategory,
        maxLength: Int,
        minLength: Int = 3
    ): List<WordEntry> {
        val primary = byCategory[category].orEmpty()
            .filter { it.text.length in minLength..maxLength }
        if (primary.size >= 12) return primary
        val fallback = allWords.filter { it.text.length in minLength..maxLength && it.category != category }
        return (primary + fallback).distinctBy { it.text }
    }

    /**
     * Selects a curated, deterministic word pool tailored to a [LevelDifficultySpec].
     * Prioritizes words in the requested [category] (and secondary world category) whose
     * length and linguistic complexity match the player's current World tier, ensuring
     * early worlds feature crisp short everyday words and later worlds feature progressively
     * longer, richer, multi-syllable vocabulary.
     */
    fun wordsForDifficulty(
        category: WordCategory,
        secondaryCategory: WordCategory?,
        spec: LevelDifficultySpec,
        desiredCount: Int,
        rng: kotlin.random.Random
    ): List<WordEntry> {
        val minLen = spec.minWordLength
        val maxLen = spec.maxWordLength
        val allowedTiers = spec.allowedWordDifficulties
        val tierOrdinal = spec.difficulty.ordinal

        fun filterPool(source: List<WordEntry>, strictTier: Boolean, strictLength: Boolean): List<WordEntry> {
            return source.filter { entry ->
                val lenOk = if (strictLength) {
                    entry.text.length in minLen..maxLen
                } else {
                    entry.text.length in maxOf(3, minLen - 1)..maxLen
                }
                val tierOk = if (strictTier) {
                    entry.difficulty in allowedTiers
                } else {
                    entry.difficulty.ordinal in maxOf(0, tierOrdinal - 1)..minOf(DifficultyLevel.entries.lastIndex, tierOrdinal + 1)
                }
                lenOk && tierOk
            }
        }

        val primarySource = byCategory[category].orEmpty()
        val secondarySource = if (secondaryCategory != null && secondaryCategory != category) {
            byCategory[secondaryCategory].orEmpty()
        } else {
            emptyList()
        }
        val globalSource = allWords

        // Build tiered candidate pools from strictest (same category + exact tier/length) to broadest fallback
        val orderedTiers: List<List<WordEntry>> = listOf(
            filterPool(primarySource, strictTier = true, strictLength = true),
            filterPool(secondarySource, strictTier = true, strictLength = true),
            filterPool(globalSource, strictTier = true, strictLength = true),
            filterPool(primarySource + secondarySource, strictTier = false, strictLength = false),
            filterPool(globalSource, strictTier = false, strictLength = false),
            globalSource.filter { it.text.length in 3..maxLen }
        )

        val picked = LinkedHashMap<String, WordEntry>()
        val targetPoolSize = desiredCount + 4 // headroom for secret word & uniqueness

        for (tierPool in orderedTiers) {
            if (picked.size >= targetPoolSize) break
            // Rank softly toward the spec's target complexity while keeping deterministic variety
            val scored = tierPool
                .filter { it.text !in picked }
                .shuffled(rng)
                .sortedByDescending { entry ->
                    val lenDelta = kotlin.math.abs(entry.text.length - spec.targetAvgWordLength)
                    val complexity = DifficultySystem.wordComplexityScore(entry)
                    val highTierBonus = if (entry.difficulty.ordinal >= tierOrdinal) 25f else 0f
                    val lengthFit = (24f - lenDelta * 5.5f)
                    val complexityWeight = if (spec.worldProfile.worldId >= 5) complexity * 0.25f else -complexity * 0.08f
                    highTierBonus + lengthFit + complexityWeight + rng.nextFloat() * 14f
                }

            for (entry in scored) {
                picked[entry.text] = entry
                if (picked.size >= targetPoolSize) break
            }
        }

        // Enforce minimum ratio of high-complexity words in mid-to-late worlds when available
        val list = picked.values.toMutableList()
        val desiredComplexCount = (desiredCount * spec.minHighComplexityRatio).toInt()
        val minComplexOrdinal = when {
            spec.worldProfile.worldId >= 8 -> DifficultyLevel.EXPERT.ordinal
            spec.worldProfile.worldId >= 5 -> DifficultyLevel.HARD.ordinal
            spec.worldProfile.worldId >= 3 -> DifficultyLevel.NORMAL.ordinal
            else -> DifficultyLevel.EASY.ordinal
        }

        val currentComplex = list.take(desiredCount).count { it.difficulty.ordinal >= minComplexOrdinal }
        if (currentComplex < desiredComplexCount) {
            val complexExtras = allWords
                .filter { it.text.length in minLen..maxLen && it.difficulty.ordinal >= minComplexOrdinal && it.text !in picked }
                .shuffled(rng)
            var needed = desiredComplexCount - currentComplex
            var insertIdx = list.lastIndex.coerceAtMost(desiredCount - 1)
            for (extra in complexExtras) {
                if (needed <= 0 || insertIdx < 0) break
                while (insertIdx >= 0 && list[insertIdx].difficulty.ordinal >= minComplexOrdinal) {
                    insertIdx--
                }
                if (insertIdx >= 0) {
                    list[insertIdx] = extra
                    insertIdx--
                    needed--
                }
            }
        }

        return list
    }

    fun findByText(text: String): WordEntry? = allWords.firstOrNull { it.text.equals(text, ignoreCase = true) }
}

