const admin = require('firebase-admin');
const fs = require('fs');

// Initialize Firebase Admin
const serviceAccountPath = 'D:\\serviceAccountKey.json';
const universityJsonPath = 'C:\\Users\\acer\\OneDrive\\Desktop\\大學json_fixed.json';

const serviceAccount = require(serviceAccountPath);

admin.initializeApp({
    credential: admin.credential.cert(serviceAccount)
});

const db = admin.firestore();

async function importUniversities() {
    console.log('🚀 Starting import...');
    
    try {
        // Read JSON file
        console.log(`📁 Reading file: ${universityJsonPath}`);
        const jsonContent = fs.readFileSync(universityJsonPath, 'utf8');
        const universities = JSON.parse(jsonContent);
        
        console.log(`📊 Parsed ${universities.length} universities\n`);
        
        // Clear existing data
        console.log('🗑️  Clearing existing university data...');
        const existingDocs = await db.collection('universities').get();
        const deletePromises = existingDocs.docs.map(doc => doc.ref.delete());
        await Promise.all(deletePromises);
        console.log(`   ✅ Deleted ${existingDocs.size} existing universities\n`);
        
        // Import in batches
        const batchSize = 500;
        let successCount = 0;
        
        for (let i = 0; i < universities.length; i += batchSize) {
            const batch = db.batch();
            const currentBatch = universities.slice(i, Math.min(i + batchSize, universities.length));
            
            for (const university of currentBatch) {
                // Generate a unique ID (use name as ID if available)
                const docId = university.name || `university_${i}`;
                const docRef = db.collection('universities').doc(docId);
                
                // Prepare data (remove any undefined fields)
                const data = {
                    address: university.address || '',
                    city: university.city || '',
                    contact: university.contact || {},
                    district: university.district || '',
                    founded: university.founded || null,
                    images: university.images || null,
                    metadata: university.metadata || {},
                    name: university.name || '',
                    nameEn: university.nameEn || '',
                    ranking: university.ranking || {},
                    statistics: university.statistics || null,
                    tuition: university.tuition || {},
                    type: university.type || 'PUBLIC',
                    website: university.website || ''
                };
                
                batch.set(docRef, data);
            }
            
            await batch.commit();
            successCount += currentBatch.length;
            console.log(`   ✅ Imported ${successCount}/${universities.length} universities`);
        }
        
        console.log(`\n🎉 Bulk import completed: ${successCount}/${universities.length} universities`);
        process.exit(0);
        
    } catch (error) {
        console.error('❌ Error:', error.message);
        console.error(error);
        process.exit(1);
    }
}

importUniversities();

