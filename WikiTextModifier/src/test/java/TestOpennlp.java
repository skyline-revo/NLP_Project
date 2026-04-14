public class TestOpennlp{
    public static void main(String[] args){
        Opennlp subjecttestone = new Opennlp();
        String text = "Like all arthropods, the tarantula is an invertebrate that relies on an exoskeleton for muscular support.[5] Like other Arachnida, a tarantula's body comprises two main parts, the prosoma (or cephalothorax) and the opisthosoma (or abdomen). The prosoma and opisthosoma are connected by the pedicel, or pregenital somite. This waist-like connecting piece is actually part of the prosoma and gives the opisthosoma a wide range of motion relative to the prosoma.\n" +
                "\n" +
                "Depending on the species, the body length of tarantulas ranges from about 5 to 11 cm (2 to 4+1⁄2 in)[6] with leg spans of 8–30 cm (3–12 in).[citation needed] Leg span is determined by measuring from the tip of the back leg to the tip of the front leg on the opposite side. Some of the largest species of tarantula may weigh over 85 g (3 oz); the largest of all, the goliath birdeater (Theraphosa blondi) from Venezuela and Brazil, has been reported to attain a weight of 170 g (6 oz)[7] and a leg-span up to 30 cm (12 in), males being longer and females greater in girth. The fang size of this tarantula reaches a maximum of 4 cm (1+1⁄2 in).[7]\n" +
                "\n" +
                "\n" +
                "Opening to a tarantula burrow\n" +
                "Theraphosa apophysis (the pinkfoot goliath) was described 187 years after the goliath birdeater, so its characteristics are not as well attested. T. blondi is generally thought to be the heaviest tara";
        String result = subjecttestone.analyze(text,false,null,null,null,0,0);
        System.out.println(result);











    }
}
