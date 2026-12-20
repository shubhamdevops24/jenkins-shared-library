def call(Map config = [:]) {
    def workDir = config.dir ?: '.'
    def apply = config.apply ?: false

    pipeline {
        agent any
        stages {
            stage('Init') {
                steps { dir(workDir) { sh 'terraform init -input=false' } }
            }
            stage('Validate') {
                steps { dir(workDir) { sh 'terraform validate' } }
            }
            stage('Plan') {
                steps { dir(workDir) { sh 'terraform plan -input=false -out=tfplan' } }
            }
            stage('Apply') {
                when { expression { apply } }
                steps {
                    input 'Apply changes?'
                    dir(workDir) { sh 'terraform apply -input=false tfplan' }
                }
            }
        }
    }
}