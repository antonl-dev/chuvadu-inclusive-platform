export const CATEGORIES = ['employment', 'education', 'skills', 'schemes', 'support'];

export const RESOURCES = [
  {
    id: 'emp-1',
    category: 'employment',
    title: 'Remote Customer Support & Data Entry (PwD Friendly)',
    organisation: 'Enable India & Partner Employers',
    summary: 'Work-from-home customer support and digital operations roles with screen-reader compatible tools and flexible hours.',
    eligibility: '12th pass / Graduate, basic computer or smartphone skills',
    location: 'Remote (All India)',
    needs: ['visual', 'mobility', 'hearing'],
    url: 'https://www.enableindia.org/',
    phone: '',
  },
  {
    id: 'emp-2',
    category: 'employment',
    title: 'Special Recruitment Drive — Government & PSU Clerical Posts',
    organisation: 'Staff Selection Commission (SSC) / PwD Quota',
    summary: '4% horizontal reservation across central government clerical, assistant, and technical roles with scribe and extra-time accommodations.',
    eligibility: 'Valid UDID / Disability Certificate (40%+)',
    location: 'Pan India',
    needs: ['visual', 'hearing', 'mobility'],
    url: 'https://ssc.gov.in/',
    phone: '',
  },
  {
    id: 'edu-1',
    category: 'education',
    title: 'Post-Matric & Top-Class Scholarship for Students with Disabilities',
    organisation: 'Department of Empowerment of Persons with Disabilities (DEPwD)',
    summary: 'Financial assistance covering tuition fees, maintenance allowance, and assistive book/device grants for college and university students.',
    eligibility: '40%+ disability, family income within scheme limits',
    location: 'National Scholarship Portal (Online)',
    needs: ['visual', 'hearing', 'mobility', 'cognitive'],
    url: 'https://scholarships.gov.in/',
    phone: '',
  },
  {
    id: 'edu-2',
    category: 'education',
    title: 'Accessible Digital Library & Audio Textbooks (Sugamya Pustakalaya)',
    organisation: 'Daisy Forum of India & Govt. of India',
    summary: 'Free online library offering thousands of accessible books in DAISY audio, Braille-ready, and large-print formats.',
    eligibility: 'Persons with visual, print, or learning disabilities',
    location: 'Online / Mobile App',
    needs: ['visual', 'cognitive'],
    url: 'https://library.daisyindia.org/',
    phone: '',
  },
  {
    id: 'skill-1',
    category: 'skills',
    title: 'Free Digital Literacy, Tally & Coding Bootcamps',
    organisation: 'Sarthak Educational Trust',
    summary: 'Free vocational and IT skill training with sign-language interpreters, screen-reader labs, and job placement support.',
    eligibility: 'Youth with disabilities (18–35 years)',
    location: 'Multiple Centres & Online',
    needs: ['visual', 'hearing', 'mobility'],
    url: 'https://sarthakindia.org/',
    phone: '+911142004200',
  },
  {
    id: 'skill-2',
    category: 'skills',
    title: 'PM-DAKSH Skill Development Training for PwDs',
    organisation: 'National Divyangjan Finance & Development Corporation (NDFDC)',
    summary: 'Short-term certified vocational training in tailoring, mobile repair, retail, and office skills with training stipend.',
    eligibility: 'Indian citizens with 40%+ disability (18–45 years)',
    location: 'District Training Partners',
    needs: ['mobility', 'hearing', 'cognitive'],
    url: 'https://nhfdc.nic.in/',
    phone: '',
  },
  {
    id: 'sch-1',
    category: 'schemes',
    title: 'UDID Card (Unique Disability ID) Registration',
    organisation: 'Ministry of Social Justice & Empowerment',
    summary: 'Single national identity card for persons with disabilities to easily access government pensions, travel concessions, and welfare schemes.',
    eligibility: 'Persons with any benchmark disability',
    location: 'Swavlamban Portal / District Hospital',
    needs: ['visual', 'hearing', 'mobility', 'cognitive'],
    url: 'https://www.swavlambancard.gov.in/',
    phone: '',
  },
  {
    id: 'sch-2',
    category: 'schemes',
    title: 'ADIP Scheme — Free Assistive Aids & Appliances',
    organisation: 'ALIMCO / DEPwD',
    summary: 'Provides free or subsidized wheelchairs, tricycles, hearing aids, smart canes, and Braille kits through assessment camps.',
    eligibility: '40%+ disability certificate & income criteria',
    location: 'District Camps & ALIMCO Centres',
    needs: ['visual', 'hearing', 'mobility'],
    url: 'https://www.alimco.in/',
    phone: '',
  },
  {
    id: 'sch-3',
    category: 'schemes',
    title: 'Niramaya Health Insurance Scheme',
    organisation: 'The National Trust',
    summary: 'Affordable health insurance cover up to ₹1 lakh for persons with Autism, Cerebral Palsy, Intellectual Disability, and Multiple Disabilities.',
    eligibility: 'Persons covered under the National Trust Act',
    location: 'Pan India (Online / Registered NGOs)',
    needs: ['cognitive', 'mobility'],
    url: 'https://thenationaltrust.gov.in/',
    phone: '',
  },
  {
    id: 'sup-1',
    category: 'support',
    title: 'National Helpline for Persons with Disabilities & Mental Health (Kiran)',
    organisation: 'Ministry of Social Justice & Empowerment',
    summary: '24/7 toll-free multilingual helpline offering counselling, crisis support, and guidance on disability rights and services.',
    eligibility: 'Open to all persons with disabilities and caregivers',
    location: 'Toll-Free Phone Support',
    needs: ['visual', 'hearing', 'mobility', 'cognitive'],
    url: '',
    phone: '18005990019',
  },
  {
    id: 'sup-2',
    category: 'support',
    title: 'National Association for the Blind (NAB) Support & Rehab',
    organisation: 'NAB India',
    summary: 'Mobility training, Braille education, assistive technology guidance, and community rehabilitation services.',
    eligibility: 'Persons with visual impairment',
    location: 'Pan India State Branches',
    needs: ['visual'],
    url: 'https://www.nabindia.org/',
    phone: '+912224932820',
  },
  {
    id: 'sup-3',
    category: 'support',
    title: 'Free Legal Aid for Disability Rights (RPwD Act 2016)',
    organisation: 'National Legal Services Authority (NALSA)',
    summary: 'Free legal representation and advice for workplace discrimination, accessibility rights, and pension/benefit disputes.',
    eligibility: 'All persons with disabilities under NALSA Act',
    location: 'District Legal Services Authorities',
    needs: ['visual', 'hearing', 'mobility', 'cognitive'],
    url: 'https://nalsa.gov.in/',
    phone: '15100',
  },
];

export function filterResources(resources, { category = 'all', need = 'all', query = '', savedIds = [] } = {}) {
  const q = query.trim().toLowerCase();
  const savedSet = new Set(savedIds);

  return resources.filter((item) => {
    if (category === 'saved') {
      if (!savedSet.has(item.id)) return false;
    } else if (category !== 'all' && item.category !== category) {
      return false;
    }

    if (need !== 'all' && !item.needs.includes(need)) {
      return false;
    }

    if (q) {
      const haystack = [
        item.title,
        item.organisation,
        item.summary,
        item.eligibility,
        item.location,
        item.category,
      ]
        .join(' ')
        .toLowerCase();
      if (!haystack.includes(q)) return false;
    }

    return true;
  });
}
