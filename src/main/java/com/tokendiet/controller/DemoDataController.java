package com.tokendiet.controller;

import com.tokendiet.model.dto.DocumentUploadResponse;
import com.tokendiet.service.DocumentService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/demo")
public class DemoDataController {

    private final DocumentService documentService;

    public DemoDataController(DocumentService documentService) {
        this.documentService = documentService;
    }

    public record PresetDataset(String id, String title, String description, String sampleQuestion, String content) {}

    private static final Map<String, PresetDataset> PRESETS = Map.of(
            "ecommerce", new PresetDataset(
                    "ecommerce",
                    "Global E-Commerce Logistics & Refund Policies",
                    "Over 2,500 tokens of return windows, expedited freight, customs declarations, and warranty terms mixed with marketing text.",
                    "What is the exact return window and refund process for international electronics purchases?",
                    """
                    Section 1: General Return & Refund Guarantee
                    The standard customer satisfaction policy allows full refunds within 30 calendar days of documented delivery for all unopened items.
                    Customers must initiate return requests through the online self-service portal to generate an authorized RMA tracking barcode.
                    Refunds are processed to the original payment method within 5 to 7 business days after our regional fulfillment center receives and inspects the item.
                    Items returned without an authorized RMA barcode may experience processing delays of up to 14 additional business days.
                    Items returned without an RMA barcode are subject to an extended verification window of up to 14 business days.
                    For electronics and computing hardware, all returned devices must include all original packaging, AC adapters, and bundled accessories.
                    Restocking fees of 15% apply strictly to opened consumer electronics unless the item arrived in a defective or cosmetically damaged state.
                    If an electronic item arrives defective or damaged, the 15% restocking fee is completely waived and return shipping is covered in full.
                    Our customer support team is always delighted to assist you with any questions and we pride ourselves on exceptional customer care.
                    We have received numerous industry awards for excellence in customer relationship management and digital commerce innovations.
                    
                    Section 2: International Freight, Customs, and Import Tariffs
                    Standard international shipping typically requires 8 to 14 business days depending on destination customs clearance velocity.
                    Expedited express international freight delivers within 3 to 5 business days across Europe, North America, and East Asia.
                    All import duties, customs tariffs, and local value-added taxes (VAT) are calculated and collected upfront at checkout under DDP terms.
                    Under Delivered Duty Paid (DDP) agreements, customers will never be charged unexpected customs clearance fees upon door delivery.
                    Deliveries under DDP shipping ensure that no surprise customs or brokerage fees are billed to the recipient at the doorstep.
                    Customers should remember that the local weather forecast predicts heavy snowfall in northern logistics hubs this weekend.
                    Logistics hubs in mountain regions often experience severe winter weather that can temporarily ground regional cargo flights.
                    Global freight rates fluctuate depending on maritime fuel surcharges and seasonal consumer demand patterns worldwide.
                    
                    Section 3: Hardware Warranty and Repair Protection
                    Every certified computing device includes a standard 12-month manufacturer limited hardware warranty covering component defects.
                    Warranty coverage includes motherboard diagnostics, memory failure replacement, and cooling system maintenance.
                    Accidental damage from liquid spills, drops, or unauthorized disassembly is explicitly excluded from standard warranty provisions.
                    Customers may optionally purchase the Extended Shield Protection Plan within 60 days of device purchase for comprehensive accidental protection.
                    Extended Shield covers up to two claims per 12-month period for drops, cracked screens, and liquid damage with a nominal $49 deductible.
                    Our engineering headquarters in Silicon Valley features state-of-the-art diagnostic laboratories and automated testing robots.
                    The team cafeteria serves freshly brewed artisan espresso and organic snacks to all visiting technicians and engineers.
                    """
            ),
            "cloud", new PresetDataset(
                    "cloud",
                    "Enterprise Cloud Infrastructure & SLA Standards",
                    "Detailed technical specs on multi-region failover, caching, rate limiting, and 99.999% uptime guarantees.",
                    "How are API rate limits enforced and what is the failover latency between primary and secondary regions?",
                    """
                    1. High Availability and Disaster Recovery Architecture
                    The enterprise cloud platform guarantees an SLA availability metric of 99.999% across multi-region active-passive deployments.
                    Primary database clusters continuously stream write-ahead transaction logs to secondary standby replicas located in adjacent availability zones.
                    In the event of an unrecoverable primary region outage, automated DNS routing failover promotes the secondary region within 120 milliseconds.
                    Automated regional failover executes within 120 milliseconds by dynamically updating Anycast BGP routing tables.
                    The failover orchestrator initiates health-check probes every 500 milliseconds to confirm cluster heartbeat and replica sync parity.
                    Our operations team enjoys participating in monthly hackathons and team building retreats across various national parks.
                    The company retreat in Yosemite was celebrated with outdoor hiking and photography workshops.
                    
                    2. Distributed Cache Invalidation and Layer 7 Rate Limiting
                    Global API edge gateways enforce token bucket rate limiting configured at 5,000 requests per minute per authenticated API key.
                    When a tenant exceeds 5,000 requests per minute, the gateway immediately returns HTTP 429 Too Many Requests with a Retry-After header.
                    Requests exceeding the 5,000 req/min quota receive an immediate HTTP 429 status code accompanied by a calculated Retry-After header.
                    Rate limit counters are synchronized across edge PoPs using an in-memory Redis cluster with eventual consistency convergence under 15ms.
                    L2 cache invalidation utilizes pub/sub message queues to evict stale entries across all edge cache nodes within 50 milliseconds.
                    Edge nodes are housed in environmentally sustainable data centers powered by 100% renewable solar and geothermal energy.
                    Data center cooling systems utilize chilled water loops designed to maximize power usage effectiveness (PUE).
                    
                    3. Data Encryption, Secret Management, and Key Rotation
                    All persistent block storage volumes and database tables are encrypted at rest using AES-256 with customer-managed KMS keys.
                    KMS encryption keys undergo mandatory cryptographic rotation every 90 days with zero disruption to active transaction pipelines.
                    In-transit network communication requires TLS 1.3 encryption with strict cipher suites and elliptic curve Diffie-Hellman ephemeral key exchanges.
                    Hardware security modules (HSM) meet FIPS 140-2 Level 3 compliance standards for cryptographic key generation and storage.
                    Security engineers frequently drink green tea during the daily standup meetings to stay alert and focused.
                    The office library contains over three hundred textbooks on distributed systems and computer vision algorithms.
                    """
            ),
            "medical", new PresetDataset(
                    "medical",
                    "Clinical Pharmacology & Drug Administration Guidelines",
                    "Clinical dosage rules, renal clearance adjustments, contraindications, and biochemical pharmacokinetics.",
                    "What are the dosage adjustments and contraindications for patients with renal impairment?",
                    """
                    Chapter 1: Pharmacokinetics and Recommended Therapeutic Dosage
                    The standard therapeutic dosage for adult patients with normal renal function is 250 mg administered orally twice daily.
                    Peak plasma concentrations (Cmax) are achieved approximately 1.5 to 2 hours following oral administration with water.
                    Steady-state pharmacokinetics are typically established within 48 to 72 hours of consistent twice-daily dosing regimens.
                    Co-administration with high-fat meals does not significantly alter the total bioavailability or area under the curve (AUC).
                    Total drug bioavailability and systemic absorption remain unaffected by whether the dose is ingested with or without food.
                    The clinical laboratory has freshly painted walls in a calm shade of pastel green to promote patient comfort.
                    Volunteers in the clinical trial were provided comfortable reading chairs and complimentary magazines.
                    
                    Chapter 2: Renal Clearance and Dose Adjustments
                    The active metabolite is predominantly eliminated via renal glomerular filtration and active tubular secretion (85% renal excretion).
                    For patients with moderate renal impairment (estimated GFR 30 to 59 mL/min/1.73m2), the recommended dose is reduced to 125 mg twice daily.
                    In cases of severe renal impairment (estimated GFR below 30 mL/min/1.73m2), dosing must be decreased to 125 mg once every 24 hours.
                    Patients with severe renal clearance reduction below 30 mL/min should receive a restricted regimen of 125 mg once daily.
                    Hemodialysis clears approximately 35% of the circulating drug; a supplemental dose of 62.5 mg should be administered post-dialysis.
                    Serum creatinine and estimated glomerular filtration rate must be evaluated prior to initiating therapy and monitored quarterly.
                    
                    Chapter 3: Absolute Contraindications and Dangerous Drug Interactions
                    Therapy is strictly contraindicated in patients with known hypersensitivity to synthetic pyrazole derivatives or related compounds.
                    Concomitant administration with potent CYP3A4 inhibitors (e.g., ketoconazole, clarithromycin) is contraindicated due to severe toxicity risks.
                    Potent CYP3A4 inhibitors cause a 4-fold increase in systemic exposure, precipitating dangerous cardiac arrhythmia risks (QTc prolongation).
                    Concurrent use with strong CYP3A4 inducers such as rifampin markedly accelerates clearance and significantly diminishes therapeutic efficacy.
                    Patients are advised to store medication in a cool, dry place away from direct sunlight and out of reach of children.
                    The pharmacy dispensing window is open Monday through Friday from 8:00 AM to 6:00 PM Eastern Standard Time.
                    """
            )
    );

    @GetMapping("/presets")
    public List<PresetDataset> getPresets() {
        return List.copyOf(PRESETS.values());
    }

    @PostMapping("/seed/{datasetId}")
    public DocumentUploadResponse seed(@PathVariable("datasetId") String datasetId) {
        PresetDataset preset = PRESETS.get(datasetId.toLowerCase());
        if (preset == null) {
            preset = PRESETS.get("ecommerce");
        }
        return documentService.uploadText(preset.id() + ".txt", preset.content());
    }
}
